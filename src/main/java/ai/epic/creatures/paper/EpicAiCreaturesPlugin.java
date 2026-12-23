package ai.epic.creatures.paper;

import ai.epic.core.api.EpicAiCoreApi;
import ai.epic.creatures.CoreContract;
import ai.epic.creatures.CreatureKinds;
import ai.epic.creatures.tools.CreaturesTools;
import ai.epic.creatures.tools.ToolAccess;
import ai.epic.creatures.tools.ToolCatalog;
import ai.epic.creatures.tools.ToolSocket;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper entry point of EpicAI Creatures. Only this package touches Paper; the rest depends on
 * EpicAI-Core's public API alone.
 *
 * <p>On enable it loads {@link EpicAiCoreApi} from Paper's services manager (Core registers it
 * before this plugin enables: {@code depend: [EpicAI-Core]}) and applies {@link CoreContract}. A
 * missing service or an unsupported API disables the plugin instead of half-running. It directs
 * no mob yet: Core serves no creature actor kind so far, so every mob keeps its vanilla AI, and
 * the startup line says so ({@link CreatureKinds}).</p>
 *
 * <p>Last it serves the AI tools ({@link CreaturesTools}) through a private {@link ToolSocket} in
 * the data folder, if the server's owner allows any with {@code ai-tools.access} in
 * {@code config.yml} ({@link ToolAccess}). That is off as shipped and in a file without it. The file
 * is written on the first start that finds none. A socket that cannot open is a warning, and the
 * plugin runs on without it. The open socket is the only state; disabling closes it. Server thread
 * only.</p>
 */
public final class EpicAiCreaturesPlugin extends JavaPlugin {
    private ToolSocket tools;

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
        this.getLogger().info("EpicAI-Core API " + CoreContract.text(core.apiVersion()) + " found; "
            + CreatureKinds.MEANING);
        this.openTools(CreaturesTools.catalog(this.getPluginMeta().getName(), this.getPluginMeta().getVersion(), core));
    }

    /** Serves the AI tools as far as the owner allows them, and writes the configuration for that if there is none. */
    private void openTools(final ToolCatalog catalog) {
        this.saveDefaultConfig();
        final ToolAccess access = ToolAccess.of(this.getConfig().get("ai-tools.access"), this.getLogger());
        if (access == ToolAccess.OFF) {
            return;
        }
        try {
            this.tools = ToolSocket.open(this.getDataFolder().toPath(), catalog, access,
                task -> this.getServer().getScheduler().runTask(this, task), this.getLogger());
        } catch (final IOException unavailable) {
            this.getLogger().log(Level.WARNING, "The AI tools are unavailable; everything else runs", unavailable);
        }
    }

    @Override
    public void onDisable() {
        if (this.tools != null) {
            this.tools.close();
            this.tools = null;
        }
    }

    private void disable(final String reason) {
        this.getLogger().severe(reason + "; disabling");
        this.getServer().getPluginManager().disablePlugin(this);
    }
}
