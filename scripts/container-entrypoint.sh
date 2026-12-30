#!/bin/sh
# Apply optional game-folder overrides, seed default options, then run the Forge client on a virtual display.
set -eu

umask 0000
client=.tests/client
mkdir -p "$client"

if [ -d /overrides ] && [ -n "$(ls -A /overrides)" ]; then
	echo "[testkit] applying overrides from /overrides"
	cp -R /overrides/. "$client"/
fi

chmod -R a+rwX "$client" /artifacts 2>/dev/null || true

if [ ! -f "$client/options.txt" ]; then
	printf 'tutorialStep:none\npauseOnLostFocus:false\n' > "$client/options.txt"
fi

exec xvfb-run -n 99 -s "-screen 0 ${TESTKIT_SCREEN_WIDTH}x${TESTKIT_SCREEN_HEIGHT}x24 -ac" \
	java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain runClient \
	-PtestkitHarnessBind=0.0.0.0 \
	-PmcWidth="${TESTKIT_WINDOW_WIDTH:-$TESTKIT_SCREEN_WIDTH}" \
	-PmcHeight="${TESTKIT_WINDOW_HEIGHT:-$TESTKIT_SCREEN_HEIGHT}" \
	-PtestkitBlockOsInput="${TESTKIT_BLOCK_OS_INPUT}"