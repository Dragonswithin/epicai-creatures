package ai.epic.creatures.tools;

import ai.epic.core.api.EpicAiCoreApi;
import ai.epic.core.api.actor.ActorKind;
import ai.epic.creatures.CoreContract;
import ai.epic.creatures.CreatureKinds;
import java.util.List;
import java.util.Map;

/**
 * What an AI assistant can ask this plugin: one operation, {@code status}, as a {@link ToolCatalog}
 * that {@link ToolSocket} serves. The plugin directs no mob yet, so there is nothing else to
 * report and nothing to change: {@link ToolAccess#FULL} allows no more than {@link ToolAccess#READ}.
 * It has no command to describe either. The Paper entry class builds the catalog.
 *
 * <p>The versions come from {@link CoreContract} and the kinds from {@link CreatureKinds}, which
 * the startup line in the server log uses too. The answer says that the kinds are not a live read.
 * Holds no state.</p>
 */
public final class CreaturesTools {
    private CreaturesTools() {
    }

    /**
     * Builds the catalog.
     *
     * @param plugin the plugin's name as in {@code plugin.yml}
     * @param version the running version
     * @param core the API service Core registered
     * @return the one operation
     */
    public static ToolCatalog catalog(final String plugin, final String version, final EpicAiCoreApi core) {
        return ToolCatalog.of(plugin, version,
                "Whether EpicAI Creatures can direct any mob yet, and on which Core API it runs.")
            .read("status", "Creatures status",
                "The version, the Core API found and required, the kinds of creature Core serves to this plugin, and what"
                    + " that means for the server's mobs.",
                ToolCatalog.Lane.SERVER, List.of(), input -> status(version, core))
            .build();
    }

    private static Map<String, Object> status(final String version, final EpicAiCoreApi core) {
        return ToolJson.object(
            "version", version,
            "core", ToolJson.object(
                "apiFound", CoreContract.text(core.apiVersion()),
                "apiRequired", CoreContract.text(CoreContract.REQUIRED_API)
            ),
            "creatureKinds", CreatureKinds.SERVED.stream().map(ActorKind::value).toList(),
            "meaning", CreatureKinds.MEANING,
            "notes", List.of("creatureKinds is what Core API " + CoreContract.text(CreatureKinds.CHECKED_API)
                + " serves, the version this plugin was last checked against. Core has no read that lists its kinds, so one"
                + " that a newer Core adds does not show here.")
        );
    }
}
