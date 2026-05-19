package br.com.mestremandou.listeners;

import br.com.mestremandou.managers.EventoManager;
import br.com.mestremandou.models.EventoSessao;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JogadorListener implements Listener {

    private final EventoManager manager;
    private final Map<UUID, Boolean> aguardandoRespawn = new HashMap<>();

    public JogadorListener(EventoManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void aoMorrer(PlayerDeathEvent event) {
        EventoSessao sessao = manager.getSessaoAtual();
        if (sessao == null) return;
        if (sessao.getEstado() != EventoSessao.Estado.RODANDO) return;

        Player morto = event.getEntity();
        UUID id = morto.getUniqueId();

        if (!sessao.getConfirmados().contains(id)) return;

        event.getDrops().clear();
        event.setDroppedExp(0);

        sessao.eliminarJogador(id);
        aguardandoRespawn.put(id, true);

        int vivos = sessao.getTotalVivos();
        Bukkit.broadcastMessage("§e[MestreMandou] §f" + morto.getName()
                + " §7foi eliminado! §f" + vivos + " §7jogadores restantes.");

        if (vivos == 1) {
            UUID vencedorId = sessao.getJogadoresVivos().iterator().next();
            Player vencedor = Bukkit.getPlayer(vencedorId);
            Bukkit.getScheduler().runTaskLater(manager.getPlugin(), () -> {
                manager.encerrarEvento(vencedor);
            }, 60L);
        } else if (vivos == 0) {
            Bukkit.getScheduler().runTaskLater(manager.getPlugin(), () -> {
                manager.encerrarEvento(null);
            }, 60L);
        }
    }

    @EventHandler
    public void aoRespawnar(PlayerRespawnEvent event) {
        Player jogador = event.getPlayer();
        UUID id = jogador.getUniqueId();

        if (!aguardandoRespawn.containsKey(id)) return;
        aguardandoRespawn.remove(id);

        EventoSessao sessao = manager.getSessaoAtual();

        Bukkit.getScheduler().runTaskLater(manager.getPlugin(), () -> {
            if (sessao != null) {
                sessao.restaurarDados(jogador);
            }
            jogador.sendMessage("§c[Mestre] Você foi eliminado! Seus itens foram devolvidos.");

            Bukkit.getScheduler().runTaskLater(manager.getPlugin(), () -> {
                jogador.updateInventory();
            }, 5L);
        }, 5L);
    }

    @EventHandler
    public void aoSair(PlayerQuitEvent event) {
        EventoSessao sessao = manager.getSessaoAtual();
        if (sessao == null) return;

        Player saiu = event.getPlayer();
        aguardandoRespawn.remove(saiu.getUniqueId());

        if (saiu.getUniqueId().equals(sessao.getMestreId())) {
            manager.cancelarTudo();
            Bukkit.broadcastMessage("§c[MestreMandou] O Mestre saiu. Evento cancelado.");
            return;
        }

        if (sessao.getEstado() == EventoSessao.Estado.RODANDO
                && sessao.getConfirmados().contains(saiu.getUniqueId())) {
            sessao.eliminarJogador(saiu.getUniqueId());

            int vivos = sessao.getTotalVivos();
            Bukkit.broadcastMessage("§e[MestreMandou] §f" + saiu.getName()
                    + " §7saiu do evento! §f" + vivos + " §7jogadores restantes.");

            if (vivos == 1) {
                UUID vencedorId = sessao.getJogadoresVivos().iterator().next();
                Player vencedor = Bukkit.getPlayer(vencedorId);
                Bukkit.getScheduler().runTaskLater(manager.getPlugin(), () -> {
                    manager.encerrarEvento(vencedor);
                }, 40L);
            }
        }
    }
}