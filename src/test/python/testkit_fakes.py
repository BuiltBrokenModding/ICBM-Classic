from types import SimpleNamespace


def fake_harness_client():
	"""Stand-in for TestKit's `harness_client`, so the script tests run without the unpacked helpers."""
	return SimpleNamespace(ACTION_WAIT_MILLIS=20000, require_success=lambda result, endpoint: result)
