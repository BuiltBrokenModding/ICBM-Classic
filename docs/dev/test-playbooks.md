# Test Playbooks

Test playbooks are reusable, step-by-step procedures for preparing or operating a manual test environment. They complement automated tests; they do not replace assertions that can be tested reliably in code. The current Minecraft UI procedures live in [`docs/tests/playbooks/`](../tests/playbooks/) and are collected into the [Minecraft UI Smoke Suite](../tests/minecraft-ui-smoke-suite.md).

## Playbook scope and location

- Keep one focused procedure in each Markdown file under `docs/tests/playbooks/`.
- Give each playbook one task with a clear starting state and a verifiable completion state. Split unrelated setup and test actions into separate playbooks that link to one another.
- Keep suite-wide names, safety rules, and pass/fail cases in the suite overview. Keep reusable operational steps in the playbook files.
- Use short, action-oriented, lowercase kebab-case file names, such as `prepare-and-confirm-suite-world.md`.

## Recommended contents

Include the following sections when they apply:

1. **Purpose:** State what the procedure accomplishes and when to use it.
2. **Prerequisites:** Identify the required app, screen, world, configuration, or earlier playbooks.
3. **Steps:** List concrete actions in order. Include exact commands or UI labels where consistency matters, plus any required wait or readiness check.
4. **Completion checks:** Describe observable conditions that prove the procedure succeeded.
5. **Failure and safety:** Say when to stop, what state must not be changed, and how to leave the environment safely.
6. **Related playbooks:** Link prerequisites and follow-up procedures using relative Markdown links.

Not every playbook needs every heading, but do not leave prerequisites, success conditions, or safety behavior implicit.

## Repeatability and safety

- Make steps repeatable and non-destructive by default. Scope any permitted changes to a dedicated test resource and state that scope explicitly.
- Preserve unrelated user data. Never make deletion, overwriting, or cleanup a default setup step; explain the safe stop condition when a pre-existing resource conflicts with the expected test state.
- Prefer observable readiness checks over fixed delays. When a wait is necessary, describe what the operator should wait to see before continuing.
- For a world-dependent test, make the missing-world branch actionable: if the expected world is not loaded or does not appear in the saved-world list, direct the tester to run the find-or-create world playbook and then the preparation/readiness playbook before continuing. Do not leave a missing prerequisite as a stop-only condition or suggest substituting another world.
- Keep procedures usable by a human or an approved game-control tool where practical. Do not assume a tool is connected; describe how to confirm its live state before sending input.
- Write for smaller agent models: say explicitly that an absent client or world is a normal starting state to fix, not a reason to stop. Reserve stop conditions for an action that was tried, retried once, and failed, or for a stated safety rule. Base readiness on screenshots and screen state rather than on tool status fields that can be stale (for example MCP `processAlive`). Put the full start-client, connect, navigate, create-world, enter-world sequence in one playbook, [Enter the test world](../tests/playbooks/enter-test-world.md), and have world-dependent playbooks call it instead of repeating or abbreviating it.
- Keep tool-status guidance consistent across playbooks and agent skills. When a playbook makes an exception to a general safety rule (such as ignoring MCP `processAlive=false`), name the exception in both places and link them to each other, so a literal reader never meets two conflicting instructions.
- For text entry, give an ordered, bounded procedure rather than "retry with other methods": how to confirm focus from screenshots (a click callback does not prove focus), the exact tool arguments and key names for each method (including upper-case letters and spaces), a check after the first key, and a stop-and-report rule when every method fails. Reference the shared procedure in [Enter the test world](../tests/playbooks/enter-test-world.md#click-and-text-entry-notes) instead of copying it.
- For UI tests that launch desktop clients, document how to reuse an existing instance, prevent duplicate launches, and close the client safely after a standalone run or the final batched test.
- Refer to the suite overview for canonical suite names and suite-wide constraints instead of letting copies drift.

## Add or update a playbook

1. Check whether an existing playbook already owns the procedure; extend it if the work remains one focused task, otherwise add a new file.
2. Document prerequisites, ordered steps, observable completion checks, and safe failure handling.
3. Add the playbook to the related suite overview and link it from other procedures that depend on it. Keep test cases in the overview and point their setup sections to the relevant playbooks.
4. Review every relative link and make sure the procedure still matches the application and test expectations.
5. Run the repository Markdown lint task described in [Markdown Lint Configuration](markdown-lint.md).

## Minecraft UI examples

The [Minecraft UI Smoke Suite](../tests/minecraft-ui-smoke-suite.md) demonstrates the pattern. It keeps shared world rules and test cases in the suite document, while client startup, world discovery/creation, world preparation, and creative-tab inspection each have their own procedure in [`docs/tests/playbooks/`](../tests/playbooks/).
