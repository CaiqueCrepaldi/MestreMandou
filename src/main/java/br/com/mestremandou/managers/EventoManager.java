package br.com.mestremandou.managers;

import br.com.mestremandou.MasterEventPlugin;
import br.com.mestremandou.models.EventoSessao;
import br.com.mestremandou.models.TipoEvento;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class EventoManager {

    private final MasterEventPlugin plugin;
    private EventoSessao sessaoAtual = null;
    private BukkitTask tarefaContagem;
    private BukkitTask tarefaLimite;

    public EventoManager(MasterEventPlugin plugin) {
        this.plugin = plugin;
    }

    public MasterEventPlugin getPlugin() {
        return plugin;
    }

    public boolean criarEvento(Player mestre, TipoEvento tipo) {
        if (sessaoAtual != null) {
            mestre.sendMessage("§c[Mestre] Já existe um evento em andamento!");
            return false;
        }
        sessaoAtual = new EventoSessao(mestre.getUniqueId(), tipo);

        for (Player p : Bukkit.getOnlinePlayers()) {
            sessaoAtual.convidar(p);
            p.sendMessage("§6[MestreMandou] §e" + mestre.getName()
                    + " §7convocou um evento de §b" + tipo.getNome()
                    + "§7! Digite §a/evento entrar §7para participar.");
        }

        mestre.sendMessage("§a[Mestre] Evento criado! Aguarde os jogadores entrarem.");
        mestre.sendMessage("§a[Mestre] Quando quiser começar, digite: §f/evento comecar");
        return true;
    }

    public void entrarNoEvento(Player jogador) {
        if (sessaoAtual == null) {
            jogador.sendMessage("§c[Mestre] Nenhum evento disponível no momento.");
            return;
        }
        if (sessaoAtual.getEstado() != EventoSessao.Estado.AGUARDANDO) {
            jogador.sendMessage("§c[Mestre] O evento já começou, aguarde o próximo!");
            return;
        }
        boolean entrou = sessaoAtual.confirmar(jogador);
        if (entrou) {
            jogador.sendMessage("§a[Mestre] Você entrou no evento! Aguarde o início.");
            Bukkit.broadcastMessage("§6[MestreMandou] §f"
                    + sessaoAtual.getTotalConfirmados() + "/100 §7jogadores confirmados!");
        } else {
            jogador.sendMessage("§c[Mestre] Evento lotado ou convite inválido.");
        }
    }

    public void iniciarContagem(Player mestre) {
        if (sessaoAtual == null || sessaoAtual.getTotalConfirmados() == 0) {
            mestre.sendMessage("§c[Mestre] Nenhum jogador confirmou presença ainda.");
            return;
        }
        sessaoAtual.setEstado(EventoSessao.Estado.INICIANDO);
        final int[] segundos = {30};

        Bukkit.broadcastMessage("§6[MestreMandou] §eO evento vai começar em §f30 segundos§e!");

        tarefaContagem = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (segundos[0] <= 0) {
                tarefaContagem.cancel();
                lancarEvento();
                return;
            }
            if (segundos[0] <= 5 || segundos[0] == 10 || segundos[0] == 20 || segundos[0] == 30) {
                Bukkit.broadcastMessage("§c[MestreMandou] Começando em §f"
                        + segundos[0] + " §csegundos!");
            }
            segundos[0]--;
        }, 0L, 20L);
    }

    private void lancarEvento() {
        sessaoAtual.setEstado(EventoSessao.Estado.RODANDO);
        Bukkit.broadcastMessage("§a[MestreMandou] §lO EVENTO COMEÇOU! Boa sorte a todos!");

        List<UUID> participantes = new ArrayList<>(sessaoAtual.getConfirmados());
        int tamanhoLote = 10;

        for (int i = 0; i < participantes.size(); i += tamanhoLote) {
            final int inicio = i;
            long delay = (i / tamanhoLote) * 5L;

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int j = inicio; j < Math.min(inicio + tamanhoLote,
                        participantes.size()); j++) {
                    Player p = Bukkit.getPlayer(participantes.get(j));
                    if (p != null) {
                        sessaoAtual.salvarDados(p);
                        p.getInventory().clear();

                        World mundo = Bukkit.getWorld(
                                plugin.getConfig().getString("arena.world")
                        );
                        double x = plugin.getConfig().getDouble("arena.x");
                        double y = plugin.getConfig().getDouble("arena.y");
                        double z = plugin.getConfig().getDouble("arena.z");

                        Location arena = new Location(mundo, x, y, z);
                        p.teleport(arena);
                        p.sendMessage("§a[Mestre] Você foi teleportado para a arena!");
                    }
                }
            }, delay);
        }

        tarefaLimite = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (sessaoAtual != null && sessaoAtual.getEstado() == EventoSessao.Estado.RODANDO) {
                Bukkit.broadcastMessage("§e[MestreMandou] Tempo esgotado! O evento encerrou.");
                encerrarEvento(null);
            }
        }, 20L * 60 * 10);
    }

    public void encerrarEvento(Player vencedor) {
        if (sessaoAtual == null) return;

        if (vencedor != null) {
            Bukkit.broadcastMessage("§6[MestreMandou] §l🏆 " + vencedor.getName()
                    + " venceu o evento de " + sessaoAtual.getTipo().getNome() + "!");
        }

        sessaoAtual.setEstado(EventoSessao.Estado.FINALIZADO);

        for (UUID id : sessaoAtual.getConfirmados()) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) {
                sessaoAtual.restaurarDados(p);
                p.sendMessage("§a[Mestre] Você foi devolvido ao seu local de origem!");
            }
        }

        if (tarefaLimite != null) tarefaLimite.cancel();
        sessaoAtual = null;
        Bukkit.broadcastMessage("§6[MestreMandou] §7Evento encerrado. Até o próximo!");
    }

    public void cancelarEvento(Player mestre) {
        if (sessaoAtual == null) {
            mestre.sendMessage("§c[Mestre] Nenhum evento ativo para cancelar.");
            return;
        }
        encerrarEvento(null);
        Bukkit.broadcastMessage("§c[MestreMandou] O evento foi cancelado pelo Mestre.");
    }

    public void cancelarTudo() {
        if (tarefaContagem != null) tarefaContagem.cancel();
        if (tarefaLimite != null) tarefaLimite.cancel();
        sessaoAtual = null;
    }

    public EventoSessao getSessaoAtual() { return sessaoAtual; }
}