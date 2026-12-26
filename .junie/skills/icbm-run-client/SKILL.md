---
name: icbm-run-client
description: Start the ICBM-Classic Minecraft development client (Forge 1.14.4 runClient) with the Gradle wrapper under the correct Java version, optionally with the MCP game-control bridge, keeping exactly one client open. Use when asked to launch, run, or start the game or client, or before any in-game or UI test.
---

# Start the ICBM-Classic development client

This skill covers launching the client. The in-game test procedures are in `docs/tests/minecraft-ui-smoke-suite.md` and `docs/tests/playbooks/` (this skill follows `start-development-client.md`; closing is `close-development-client.md`).

## Java version (read this first)

- The project targets **Java 8**: `build.gradle` -> `java.toolchain.languageVersion`. Minecraft 1.14.4 / Forge client runs on JDK 8.
- The Gradle wrapper is **7.3.3** and cannot start on a new default JDK (Java 27 fails). Run Gradle with `JAVA_HOME` pointing at JDK 8, for this terminal process only. Do not change the permanent `JAVA_HOME`.

```powershell
Get-ChildItem 'C:\Program Files\Eclipse Adoptium','C:\Program Files\Java',"$env:USERPROFILE\.jdks" -ErrorAction SilentlyContinue | Where-Object Name -match '8\.|1\.8|jdk8' | Select-Object FullName
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.514.1-hotspot'   # replace with the path found
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version   # must report 1.8.x
```

On macOS or Linux use `export JAVA_HOME=<jdk8 path>` and `./gradlew`.

## Before launching: exactly one client

1. List running Minecraft/Java processes and identify whether one is already this project's development client. Do not rely on an MCP `ping` alone.
2. If the intended client is already running, reuse it; do not launch another one.
3. If another or unidentified Minecraft client is running, stop and ask the user. Never force-terminate processes you do not clearly own.
4. Do not delete or overwrite existing worlds in `run/saves`.

## Commands

Run from the repository root, after setting Java as above.

| Goal | Command |
|------|---------|
| Plain development client | `.\gradlew.bat runClient` |
| Client with the MCP game-control bridge (for agent-driven tests) | `.\gradlew.bat runClient '-PmcpRemoteControl=true'` |
| Development server (no client) | `.\gradlew.bat runServer` |

Facts:

- `runClient` blocks until the game exits. When an agent starts it, run it as a **background** process so the session can keep working, and read its output log for progress.
- The working directory is `run/` (not committed). Logs are in `run/logs/latest.log`.
- `-PmcpRemoteControl=true` sets the `mcp.remote_control` and `mcp.background_input` system properties (see `build.gradle`) and is configured with `.junie/mcp/mcp.json` (`minecraft-mod-mcp`). When using the bridge, confirm `ping` responds and reports the live client before sending input.
- The first launch downloads Minecraft, Forge, and mappings and can take many minutes.

## Verify the client is up

- The Minecraft title screen is visible and accepts input, and exactly one client is open.
- In the console, startup ends with the mod loading and resource reload finishing, with no crash report. On failure check `run/logs/latest.log` and `run/crash-reports/`.
- If the client does not reach the title screen, record the failure and stop; do not retry by starting a second client.

## Shutting down

Use **Save and Quit** and close the window normally (see `docs/tests/playbooks/close-development-client.md`). Stop the background Gradle process only after the game has exited. Never delete a test world as cleanup.

## Report

State the exact command, Java version used, whether the bridge was enabled, and whether the title screen was reached.

## Common failures

| Symptom | Fix |
|---------|-----|
| Unsupported class-file major version / Gradle will not start | Gradle ran on a too-new JDK; set `JAVA_HOME` to JDK 8 |
| No matching toolchain for Java 8 | JDK 8 not installed or not discoverable |
| MCP reports disconnected/stale client | Reload the MCP host; do not launch a second client as a workaround |
