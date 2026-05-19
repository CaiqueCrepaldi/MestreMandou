package br.com.mestremandou.commands;

import br.com.mestremandou.managers.EventoManager;
import br.com.mestremandou.models.TipoEvento;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class EventoCommand implements CommandExecutor {

    private final EventoManager manager;

    public EventoCommand(EventoManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd,
                             String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Apenas jogadores podem usar este comando.");
            return true;
        }

        if (args.length == 0) {
            p.sendMessage("§6Uso: §f/evento <iniciar|entrar|comecar|encerrar|cancelar>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "iniciar" -> {
                if (!p.hasPermission("mestremandou.mestre")) {
                    p.sendMessage("§cVocê não tem permissão para isso.");
                    return true;
                }
                TipoEvento tipo = args.length > 1
                        ? TipoEvento.fromString(args[1]) : TipoEvento.PVP;
                manager.criarEvento(p, tipo);
            }
            case "entrar"   -> manager.entrarNoEvento(p);
            case "comecar"  -> {
                if (!p.hasPermission("mestremandou.mestre")) {
                    p.sendMessage("§cVocê não tem permissão para isso.");
                    return true;
                }
                manager.iniciarContagem(p);
            }
            case "encerrar" -> {
                if (!p.hasPermission("mestremandou.mestre")) {
                    p.sendMessage("§cVocê não tem permissão para isso.");
                    return true;
                }
                manager.encerrarEvento(null);
            }
            case "cancelar" -> {
                if (!p.hasPermission("mestremandou.mestre")) {
                    p.sendMessage("§cVocê não tem permissão para isso.");
                    return true;
                }
                manager.cancelarEvento(p);
            }
            default -> p.sendMessage("§6Uso: §f/evento <iniciar|entrar|comecar|encerrar|cancelar>");
        }
        return true;
    }
}