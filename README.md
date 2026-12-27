# Info

ICBM-Classic is an addon for the game Minecraft via MinecraftForge. It provides a series of small explosive missiles and launchers.

Discord: https://discord.gg/KcT6eGWxYE

## Description

ICBM is a Minecraft Mod that introduces intercontinental ballistic missiles to Minecraft. But the fun doesn't end there! This mod also features many different explosives, missiles and machines classified in four different tiers. If strategic warfare, carefully coordinated airstrikes, messing with matter and general destruction are up your alley, then this mod is for you!

## AI Disclaimer

<details>
<summary>Maintenance Support, Never replaces people</summary>

AI is used to assist in the development of this project. See our [AI Usage Policy](docs/policies/ai-usage-policy.md) for the full rules.

* AI is **not** used for asset generation, translations, or content creation.
* AI **is** used to assist with testing, bug hunting, quality checks, and migration work.
* Humans are involved in creating, developed, and improved the mod
* Humans review all changes, regardless how small
* Humans test all changes, regardless how small
* Humans are not required to leverage AI, it is optional
* AI job is purely to minimize the effort required to maintain the project.
* The team will always prioritize human work over AI work.

> From Robin - While not everyone will agree on AI usage, it has become a non-ignorable tool. While I will continue to develop all content and improves by hand. It is no longer realistic to maintain the mod without AI assistance. This isn't even due to the technology itself. Rather the mods have been a struggle to maintain for a long time. Very few have stepped up to support that effort. To keep the mods from getting left behind and due to my own professional experience building AI... I've elected to leverage the tooling when possible. For me this will always be testing and migration focused. Doing the grunt work that has always held the project back. While spending my limited energy on creating content, improving what we have, and doing the creative work AI can't... honestly shouldn't do.
> 
> If anyone sees me slipping on this due call me out. I rather stay focused on the creative work. Would prefer not to slip into a hard engineering mindset of shipping regardless of the cost. As I do this professionally, while I ship solid code (F' vibe coding) and it does feel soulless having AI write 100k lines of code. These mods have always been a soulful focus of creativity and magic. AI could easily kill that if not careful managed and used. 
> 
> My current plan is to focus on testing and migration. Then expand out to other automations and improvements. Lot of this will be focused on catching mistakes and removing manual work. Such as verifying translations, updating mod versions, and templates... etc. Much of this will end up as scripts that AI just run. This way I minimize the AI usage and ethical impact of it's usage. To minimize more, most of the AI runtime will be local to reduce data-centers. As I have old recycled hardware that I can ensure is more ethically setup. Even then this is gray area and I hope one day to not need it. 

</details>

## Install

* Install the latest stable forge/neo-forge
* Add mod to ./mods folder

## Download

* Modrith: https://modrinth.com/mod/icbm
* Curse: https://www.curseforge.com/minecraft/mc-mods/icbm

## Roadmap and task boards

Our active work and plans for the future are tracked via Codecks.

| Board                                                                                            | Audience         | Description                                                                                                                               |
|--------------------------------------------------------------------------------------------------|------------------|-------------------------------------------------------------------------------------------------------------------------------------------|
| [Public](https://open.codecks.io/voltz)                                                          | Everyone         | Public facing, non-developer link for all BuiltBrokenModding (BBM) projects. The ICBM section/deck within it is specific to this project. |
| [Developers](https://builtbroken.codecks.io/decks)                                               | Team only (auth) | Developer URL, requires authentication.                                                                                                   |
| [Silo Lab Idea Box](https://open.codecks.io/voltz/decks/32-silo-lab-idea-box)                    | Everyone         | Inbox for new ideas/suggestions.                                                                                                          |
| [Silo Workshop Planned Work](https://builtbroken.codecks.io/decks/14-silo-workshop-planned-work) | Everyone         | Work that is planned.                                                                                                                     |
| [Update: Beyond 1.12](https://builtbroken.codecks.io/decks/13-update-beyond-1-12)                | Everyone         | Tracks the current migration from MC 1.12 to newer versions such as MC 1.14.                                                              |

Other decks under ICBM are specific feature sets of tasks that go together.

## Policies

See [Policies](docs/policies/README.md) for a complete list, including high-level summaries of each policy document.

| Policy                                                | Description                   |
|-------------------------------------------------------|-------------------------------|
| [Ports](docs/policies/ports-policy.md)                | Our full ports policy.        |
| [Pull Requests](docs/policies/pull-request-policy.md) | Our full pull request policy. |
| [AI Usage](docs/policies/ai-usage-policy.md)          | Our full AI usage policy.     |

## Credits

Assets: [Artist Credits and Licenses](src/main/resources/assets/icbm/Credits.md)

<details>
<summary>People</summary>

### Team

| Name        | Github                           | Role                                                     |
|-------------|----------------------------------|----------------------------------------------------------|
| bl4ckscore3 |                                  | BBM Staff, Supporting dev                                |
| Robin       | https://github.com/DarkGuardsman | Owner of BBM and Primary Developer, Original co-dev 2011 |
| GHXX        |                                  | BBM Staff, Supporting dev                                |
| Dmod        |                                  | BBM Staff, DevOps                                        |

### Contributors

See git history for complete list. Following list is more specific contributions for visibility.

| Name      | Github                       | Role                                |
|-----------|------------------------------|-------------------------------------|
| Calcalvia | https://github.com/calclavia | Original Author, 2010 - 2014        |
| kmecpp    |                              | 1.7.10 support and bug fixes        |
| Graugger  |                              | Assets                              |
| M1W3st    |                              | 1.7.10 Grenade textures             |
| Tgame14   | https://github.com/tgame14   | Co-Dev, 1.5.2 versions              |
| LetterN   |                              | 1.12.2, launcher firing delay logic |
| Vexatos   | https://github.com/Vexatos   | Translations                        |

</details>

## Development

### Getting started

See the [development setup guide](docs/development-setup.md) for installing the required JDK, building with the Gradle wrapper, and optionally configuring IntelliJ IDEA.

### Commit messages

Follow the shared [Conventional Commits guide](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/conventional-commits) when creating commits. See the [developer guide](docs/dev/README.md#commit-messages) for how it applies to this project.
