package ai.epic.creatures.paper;

import ai.epic.core.api.EpicAiCoreApi;
import ai.epic.creatures.CoreContract;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper entry point of EpicAI Creatures. Only this package touches Paper; the rest depends on
 * EpicAI-Core's public API alone.
 *
 * <p>On enable it loads {@link EpicAiCoreApi} from Paper's services manager (Core registers it
 * before this plugin enables: {@code depend: [EpicAI-Core]}) and applies {@link CoreContract}. A
 * missing service or an unsupported API disables the plugin instead of half-running. It directs
 * no mob yet: Core serves no creature actor kind so far, so
 * every mob keeps its vanilla AI. Holds no state; server thread only.</p>
 */
public final class EpicAiCreaturesPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        final EpicAiCoreApi core = this.getServer().getServicesManager().load(EpicAiCoreApi.class);
        if (core == null) {
            this.disable("EpicAI-Core's API service is not registered");
            return;
        }
        final Optional<String> refusal = CoreContract.refusal(core);
        if (refusal.isPresent()) {
            this.disable(refusal.get());
            return;
        }
        this.getLogger().info("EpicAI-Core API " + core.apiVersion().major() + "." + core.apiVersion().minor()
            + " found; no creature actor kind is served yet, so every mob keeps its vanilla AI");
    }

    private void disable(final String reason) {
        this.getLogger().severe(reason + "; disabling");
        this.getServer().getPluginManager().disablePlugin(this);
    }
}
