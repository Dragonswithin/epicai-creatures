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

## AI tools

While the server runs, an AI assistant on the same computer can ask the plugin
about its state. So far there is one read and nothing to change.

**The tools are off until you switch them on.** The plugin writes
`plugins/EpicAI-Creatures/config.yml` at its first start, also after an update
from a version that had no such file. Set `ai-tools.access` to `"read"` there
and restart the server. The third value, `"full"`, allows no more than `"read"`
in this version.

| Read | What it answers |
| --- | --- |
| `status` | The plugin version, the Core API version found and required, which creature kinds Core offers (none so far) and what that means for the server's mobs. |

The kinds are those of the Core version this release was checked against, because
Core has no list to ask for. The answer holds nothing about players or worlds. An
assistant whose model runs on somebody else's computers sends it there.

### Connect an assistant

The plugin's jar is also the program that an assistant starts to reach the
running plugin: an MCP
([Model Context Protocol](https://modelcontextprotocol.io)) server on standard
input and output. It opens no port. With Claude Code, for example:

```sh
claude mcp add epicai-creatures -- java -jar /path/to/server/plugins/epicai-creatures-0.1.0-SNAPSHOT.jar mcp
```

Other assistants take the same command in their MCP settings. It needs Linux or
macOS, the Java version that runs the server, and the system account that runs
the server. The assistant gets three tools: `plugin_tools` lists the operations,
`plugin_call` runs one, and `plugin_apply` is for changes, of which this plugin
has none yet. The plugin cannot see whether you agreed to a change, so allow only
the first two for good and have your assistant's program ask you before each
`plugin_apply`. To test the connection, run the `java` command with `check` in
place of `mcp`.

The file name holds the version, so the command changes with the version. The
running plugin decides what is allowed, and no tool can change
`ai-tools.access`. The program reaches it through `ai-tools.sock`, a private file
in the plugin's folder that is there while the server runs with the tools on.

## Planned behavior

Fish are the first planned creature type. Creatures will decide when to swim,
school or flee. Core must first expose creature control and underwater navigation
through its public API. Paper dependencies stay in the bootstrap package.

## License

[GNU General Public License version 3 only](LICENSE) (`GPL-3.0-only`).
