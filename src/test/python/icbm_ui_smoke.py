#!/usr/bin/env python3
"""Start the Docker client, create or reuse the ICBM UI smoke world, and record the run."""

import argparse
import os
import secrets
import shutil
import socket
import subprocess
import sys
import time
from pathlib import Path


TEST_NAME = "icbm_ui_smoke_testing"
WORLD_NAME = "ICBM UI smoke testing"
VIDEO_NAME = "icbm_ui_smoke_testing"
COMPOSE_PROJECT_NAME = "icbm-classic"
HARNESS_PORT = 9090
DEFAULT_SCREEN = (1280, 720)
BLOCK_WAIT_TIMEOUT = 5
BLOCK_POLL_SECONDS = 0.1
# Traders and animals, present even in peaceful worlds, can stand between the player and the block being clicked.
# They are moved out of the world as killed ones stay clickable while their death animation plays.
CLEAR_NEARBY_ENTITIES_COMMAND = "/tp @e[type=!minecraft:player,distance=..64] 0 -200 0"


def parse_size(value):
	try:
		width, height = (int(part) for part in value.lower().split("x"))
	except ValueError as error:
		raise argparse.ArgumentTypeError("Expected WIDTHxHEIGHT, for example 1280x720") from error
	if width < 1 or height < 1:
		raise argparse.ArgumentTypeError("Screen dimensions must be positive")
	return width, height


def project_path(project_root, value):
	path = Path(value).expanduser()
	return path.resolve() if path.is_absolute() else (project_root / path).resolve()


def block_matches(block, expected_key):
	return block is not None and block.loaded and block.key == expected_key


def wait_for_block(harness, query, expected_key, timeout=BLOCK_WAIT_TIMEOUT):
	"""Read a block until it matches, as chat commands take a few ticks to reach the client world.

	Returns the last block read, so that the caller's check reports what was there when it never matched.
	"""
	deadline = time.monotonic() + timeout
	while True:
		block = harness.getBlock(query)
		if block_matches(block, expected_key) or time.monotonic() >= deadline:
			return block
		time.sleep(BLOCK_POLL_SECONDS)


def harness_action(method, endpoint, *arguments):
	"""Call a harness endpoint that changes the game, wait for it and return its payload."""
	from harness_client import ACTION_WAIT_MILLIS, require_success

	return require_success(method(*arguments, ACTION_WAIT_MILLIS), endpoint)


def container_slot_at(container_slots, position):
	x, y = position
	slots = getattr(container_slots, "slots", None) or ()
	matches = [slot for slot in slots if slot.bounds is not None
			and slot.bounds.startX <= x < slot.bounds.endX and slot.bounds.startY <= y < slot.bounds.endY]
	if len(matches) > 1:
		raise ValueError("More than one container slot covers position {}".format(position))
	return matches[0] if matches else None


def container_slot_item_key(slot):
	if slot is None or slot.stack is None or slot.stack.item is None:
		return None
	return slot.stack.item.key


def container_slot_description(slot):
	if slot is None:
		return None
	if slot.stack is None:
		return {"index": slot.index, "item": None, "count": 0}
	return {"index": slot.index, "item": container_slot_item_key(slot), "count": slot.stack.count}


def load_testkit(project_root, testkit_root):
	python_helpers = project_root / "build" / "testkit" / "testkit-python"
	if not python_helpers.is_dir():
		raise RuntimeError("TestKit Python helpers are missing; run .\\gradlew.bat testkitPythonUnpack first")

	local_dependencies = project_root / ".scratch" / "testkit-python-deps"
	if local_dependencies.is_dir():
		sys.path.insert(0, str(local_dependencies))
	sys.path.insert(0, str(python_helpers))

	try:
		import harness_steps
		import harness_test_utils
	except ImportError as error:
		raise RuntimeError("TestKit Python dependencies are unavailable; install the ZIP requirements first") from error

	tools = testkit_root / "python" / "tools"
	if not (tools / "container_suite.py").is_file():
		raise RuntimeError("TestKit container helpers were not found under {}; use --testkit-root".format(testkit_root))
	sys.path.insert(0, str(tools))
	import checkout_paths  # noqa: F401
	from container_suite import run_check

	return harness_steps, harness_test_utils, run_check


def ensure_harness_port_is_free():
	with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as probe:
		try:
			probe.bind(("127.0.0.1", HARNESS_PORT))
		except OSError as error:
			raise RuntimeError("127.0.0.1:{} is already in use; stop the existing client before starting this check".format(
				HARNESS_PORT)) from error


def copy_game_log(game_directory, output_directory, report):
	source = game_directory / "logs" / "latest.log"
	destination = output_directory / "game" / "logs" / "latest.log"
	try:
		if not source.is_file():
			report.check("the game log exists", False, str(source))
			return
		destination.parent.mkdir(parents=True, exist_ok=True)
		shutil.copy2(source, destination)
		report.check("the game log was copied into this run's output", destination.is_file(), str(destination))
	except OSError as error:
		report.fail_with_exception("the game log was copied into this run's output", error)


def make_world_check(harness_steps, game_directory):
	def check(container, harness, driver, report):
		steps = harness_steps.HarnessSteps(harness, driver, report, game_directory=game_directory, screenshots=True)
		recording_started = False
		try:
			container.start_video(VIDEO_NAME, frame_rate=15)
			recording_started = True

			steps.wait_for_main_menu()
			outcome = steps.enter_world(
				harness_steps.WorldSettings(WORLD_NAME, game_mode="creative", world_type="superflat"),
				create_if_missing=True,
			)
			report.note("world", {"name": WORLD_NAME, "outcome": outcome})
			steps.run_chat_commands(harness_steps.PEACEFUL_DAY_COMMANDS)
			driver.screenshot("peaceful_superflat_world")
			steps.save_and_quit()
			report.check("the smoke world was saved", steps.world_saved(WORLD_NAME))
		finally:
			if recording_started:
				try:
					video = container.stop_video()
					composed = container.last_composed_video
					video_info = container.probe_video()
					report.check("the raw video was recorded", video.is_file() and video.stat().st_size > 0, str(video))
					report.check("the annotated video was rendered", composed is not None and composed.is_file()
							and composed.stat().st_size > 0, str(composed))
					report.check("the video contains frames", video_info["frames"] > 0, video_info)
					report.note("video", {"raw": str(video), "annotated": str(composed), "details": video_info})
				except Exception as error:
					report.fail_with_exception("the smoke-test video was finalized", error)
			copy_game_log(game_directory, container.output_directory, report)

	return check


def build_parser(project_root, description=__doc__):
	parser = argparse.ArgumentParser(description=description)
	parser.add_argument("--testkit-root", type=Path, default=None, metavar="FOLDER",
			help="MinecraftJunit checkout (default: sibling ../MinecraftJunit)")
	parser.add_argument("--output-root", type=Path, default=project_root / ".test", metavar="FOLDER",
		help="Root for timestamped TestKit output (default: .test)")
	parser.add_argument("--game-directory", type=Path, default=None, metavar="FOLDER",
		help="Persistent client game folder (default: .tests/container/game)")
	parser.add_argument("--screen", type=parse_size, default=DEFAULT_SCREEN, metavar="WIDTHxHEIGHT",
		help="Virtual display and game window size (default: %(default)s)")
	parser.add_argument("--engine", choices=("podman", "docker"), default=None,
		help="Container engine (default: TESTKIT_CONTAINER_ENGINE, then Podman, then Docker)")
	parser.add_argument("--ready-timeout", type=float, default=900,
		help="Seconds to wait for the client harness (default: %(default)s)")
	return parser


def select_engine(requested):
	engine = requested or os.environ.get("TESTKIT_CONTAINER_ENGINE")
	if engine is None:
		engine = "podman" if shutil.which("podman") else "docker"
	if shutil.which(engine) is None:
		raise RuntimeError("Container engine {!r} was not found on PATH".format(engine))
	return engine


def main(argv=None, check_factory=make_world_check, test_name=TEST_NAME):
	project_root = Path(__file__).resolve().parents[3]
	args = build_parser(project_root, description=check_factory.__doc__ or __doc__).parse_args(argv)
	testkit_root = args.testkit_root or Path(os.environ.get("TESTKIT_REPOSITORY", project_root.parent / "MinecraftJunit"))
	testkit_root = testkit_root.expanduser().resolve()
	harness_steps, harness_test_utils, run_check = load_testkit(project_root, testkit_root)

	output_root = project_path(project_root, args.output_root)
	output_directory = Path(harness_test_utils.create_test_output_directory(test_name, output_root=output_root)).resolve()
	game_directory = args.game_directory or Path(
		os.environ.get("TESTKIT_GAME_DIR", project_root / ".tests" / "container" / "game"))
	game_directory = project_path(project_root, game_directory)
	game_directory.mkdir(parents=True, exist_ok=True)

	maven_repository = Path(os.environ.get("MAVEN_REPO_DIR", Path.home() / ".m2" / "repository")).expanduser().resolve()
	if not maven_repository.is_dir():
		raise RuntimeError("Maven local repository was not found: {}".format(maven_repository))
	ensure_harness_port_is_free()

	engine = select_engine(args.engine)
	compose = [engine, "compose", "-f", str(project_root / "compose.yaml"), "-p", COMPOSE_PROJECT_NAME]
	environment = os.environ.copy()
	environment["MAVEN_REPO_DIR"] = str(maven_repository)
	environment["TESTKIT_GAME_DIR"] = str(game_directory)
	environment["TESTKIT_ARTIFACTS_DIR"] = str(output_directory)
	environment["TESTKIT_OVERRIDES_DIR"] = str(project_path(
		project_root, os.environ.get("TESTKIT_OVERRIDES_DIR", ".tests/container/overrides")))
	launch_token = secrets.token_urlsafe(32)
	environment["TESTKIT_HARNESS_TOKEN"] = launch_token
	environment["TESTKIT_SCREEN_WIDTH"] = str(args.screen[0])
	environment["TESTKIT_SCREEN_HEIGHT"] = str(args.screen[1])
	environment["TESTKIT_WINDOW_WIDTH"] = str(args.screen[0])
	environment["TESTKIT_WINDOW_HEIGHT"] = str(args.screen[1])
	environment["TESTKIT_BLOCK_OS_INPUT"] = "true"

	compose_state = subprocess.run(compose + ["ps", "-q"], cwd=str(project_root),
			env=environment, capture_output=True, text=True, check=True)
	if compose_state.stdout.strip():
		raise RuntimeError("The {} Compose project already has a client; stop it before running this check".format(
			COMPOSE_PROJECT_NAME))

	previous_token = os.environ.get("TESTKIT_HARNESS_TOKEN")
	started = False
	try:
		os.environ["TESTKIT_HARNESS_TOKEN"] = launch_token
		started = True
		subprocess.run(compose + ["up", "--build", "--detach"], cwd=str(project_root), env=environment,
				check=True, timeout=1800)
		container_id = subprocess.run(compose + ["ps", "-q"], cwd=str(project_root),
				env=environment, capture_output=True, text=True, check=True).stdout.strip()
		if not container_id:
			raise RuntimeError("Compose did not start the ICBM client container")

		report = run_check(test_name, check_factory(harness_steps, game_directory), screen=args.screen,
				window=args.screen, block_os_input=True, engine=engine, ready_timeout=args.ready_timeout,
				attach={"name": container_id, "port": HARNESS_PORT, "output_directory": output_directory})
		print("TestKit output: {}".format(output_directory))
		return 0 if report.ok else 1
	finally:
		try:
			if started:
				stopped = subprocess.run(compose + ["down"], cwd=str(project_root), env=environment,
						capture_output=True, text=True, check=False, timeout=300)
				if stopped.returncode != 0:
					print("Warning: Compose cleanup failed: {}".format(stopped.stdout.strip()), file=sys.stderr)
		finally:
			if previous_token is None:
				os.environ.pop("TESTKIT_HARNESS_TOKEN", None)
			else:
				os.environ["TESTKIT_HARNESS_TOKEN"] = previous_token


if __name__ == "__main__":
	try:
		sys.exit(main())
	except (OSError, RuntimeError, subprocess.SubprocessError) as error:
		print("ICBM UI smoke test failed: {}".format(error), file=sys.stderr)
		sys.exit(1)