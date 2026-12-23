package ai.epic.creatures;

import ai.epic.core.api.ApiVersion;
import ai.epic.core.api.EpicAiCoreApi;
import ai.epic.core.api.PluginKey;
import java.util.Optional;

/**
 * This plugin's terms with EpicAI-Core: the API generation it needs and the plugin key it submits
 * every Core request under. The Paper bootstrap ({@code ai.epic.creatures.paper.EpicAiCreaturesPlugin})
 * applies {@link #refusal} before it composes the plugin.
 *
 * <p>The version rule is Core's own {@link ApiVersion#supports}: the same major generation and at
 * least the minimum minor version declared below. Stateless and free of
 * Paper.</p>
 */
public final class CoreContract {
    /**
     * Minimum supported Core API. Raise this when new behavior requires a newer contract.
     */
    public static final ApiVersion REQUIRED_API = new ApiVersion(3, 0);

    /** The key this plugin submits under: its {@code plugin.yml} name {@code EpicAI-Creatures} in lower case. */
    public static final PluginKey PLUGIN_KEY = new PluginKey("epicai-creatures");

    private CoreContract() {
    }

    /**
     * Explains why this plugin cannot run on the Core API it found, if it cannot.
     *
     * @param core the API service Core registered
     * @return the operator-readable refusal, or empty when the API supports {@link #REQUIRED_API}
     */
    public static Optional<String> refusal(final EpicAiCoreApi core) {
        final ApiVersion found = core.apiVersion();
        if (found.supports(REQUIRED_API)) {
            return Optional.empty();
        }
        return Optional.of("EpicAI-Core API " + text(found) + " does not support " + text(REQUIRED_API));
    }

    /**
     * Formats a version as {@code major.minor}, for every line and answer that names one.
     *
     * @param version the version
     * @return its dotted text
     */
    public static String text(final ApiVersion version) {
        return version.major() + "." + version.minor();
    }
}
