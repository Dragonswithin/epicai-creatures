# EpicAI Creatures

An early Paper 26.3 plugin scaffold for creature behavior powered by
[EpicAI-Core](https://github.com/Dragonswithin/epicai_core).
**This version leaves vanilla mob AI unchanged.** It checks for Core's API
service at startup and disables itself if the service is missing or incompatible.

## Build and test

With JDK 25 and Bash, clone both projects into the same parent directory:

```sh
git clone https://github.com/Dragonswithin/epicai_core.git
git clone https://github.com/Dragonswithin/epicai-creatures.git
cd epicai-creatures
scripts/build.sh
```

The script builds Core's API jar, reads its Paper version, then runs the
Creatures tests and dependency checks. Set `EPIC_AI_CORE_ROOT` to use a
different Core checkout. To reuse a prebuilt API jar, set `EPIC_AI_CORE_API_JAR`
to its absolute path; the Core checkout still supplies the Paper version.

## Install

Build the Core runtime with `./gradlew jar` in the Core checkout. Place its
runtime jar and `build/libs/epicai-creatures-0.1.0-SNAPSHOT.jar` from this
project in the server's `plugins/` directory. Restart and check the startup
log for the detected API version. The API jar is only for compilation.

## Planned behavior

Fish are the first planned creature type. Creatures will decide when to swim,
school or flee. Core must first expose creature control and underwater navigation
through its public API. Paper dependencies stay in the bootstrap package.

## License

[GNU General Public License version 3 only](LICENSE) (`GPL-3.0-only`).
