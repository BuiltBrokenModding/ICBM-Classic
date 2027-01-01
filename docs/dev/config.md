# Config Files

This guide is for human contributors and coding agents porting or adding settings. The 1.12 `@Config` classes in `icbm.classic.config` are being moved to Forge `ForgeConfigSpec`. A class that still has commented-out `@Config` annotations is not ported yet, and its values cannot be changed by players.

## Ported classes

`ConfigRegistry` registers each ported class and holds the file names.

| Class          | File                      | Type   |
|----------------|---------------------------|--------|
| `ConfigMain`   | `icbmclassic-main.toml`   | Server |
| `ConfigClient` | `icbmclassic-client.toml` | Client |
| `ConfigDebug`  | `icbmclassic-debug.toml`  | Server |

Client files are in the game's `config` folder. Server files are in the `serverconfig` folder of each world, and pack defaults go in `defaultconfigs`.

## Porting a class

- Use one file for each 1.12 config file. Forge 1.14 does not create sub folders, so keep the names flat.
- Keep the 1.12 key names and defaults.
- Callers read values with `.get()`. Before a file is loaded, `.get()` returns the default.
- If other data is built from a value, rebuild it in `ConfigRegistry.onConfigChanged`.
- Add a test for the keys and defaults, like `ConfigMainTest`.
