package br.com.mestremandou;

import br.com.mestremandou.commands.EventoCommand;
import br.com.mestremandou.listeners.JogadorListener;
import br.com.mestremandou.managers.EventoManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MasterEventPlugin extends JavaPlugin {

    private EventoManager eventoManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        eventoManager = new EventoManager(this);

        getCommand("evento").setExecutor(new EventoCommand(eventoManager));
        getServer().getPluginManager().registerEvents(
                new JogadorListener(eventoManager), this
        );

        getLogger().info("=== MestreMandou ativado com sucesso! ===");
    }

    @Override
    public void onDisable() {
        if (eventoManager != null) {
            eventoManager.cancelarTudo();
        }
        getLogger().info("=== MestreMandou desativado. ===");
    }

    public EventoManager getEventoManager() {
        return eventoManager;
    }
}