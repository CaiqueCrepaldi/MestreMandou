package br.com.mestremandou.models;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class EventoSessao {

    public enum Estado { AGUARDANDO, INICIANDO, RODANDO, FINALIZADO }

    private final UUID mestreId;
    private final TipoEvento tipo;
    private final Set<UUID> convidados = new HashSet<>();
    private final Set<UUID> confirmados = new HashSet<>();
    private final Map<UUID, Location> locaisOriginais = new HashMap<>();
    private final Map<UUID, ItemStack[]> inventariosOriginais = new HashMap<>();
    private final Set<UUID> jogadoresVivos = new HashSet<>();
    private Estado estado = Estado.AGUARDANDO;

    public EventoSessao(UUID mestreId, TipoEvento tipo) {
        this.mestreId = mestreId;
        this.tipo = tipo;
    }

    public void convidar(Player p) {
        convidados.add(p.getUniqueId());
    }

    public boolean confirmar(Player p) {
        if (!convidados.contains(p.getUniqueId())) return false;
        if (confirmados.size() >= 100) return false;
        confirmados.add(p.getUniqueId());
        return true;
    }

    public void salvarDados(Player p) {
        Location loc = p.getLocation().clone();
        ItemStack[] inv = new ItemStack[p.getInventory().getContents().length];

        for (int i = 0; i < p.getInventory().getContents().length; i++) {
            ItemStack item = p.getInventory().getContents()[i];
            if (item != null) {
                inv[i] = item.clone();
            }
        }

        locaisOriginais.put(p.getUniqueId(), loc);
        inventariosOriginais.put(p.getUniqueId(), inv);
        jogadoresVivos.add(p.getUniqueId());
    }

    public void restaurarDados(Player p) {
        Location local = locaisOriginais.get(p.getUniqueId());
        ItemStack[] inventario = inventariosOriginais.get(p.getUniqueId());

        if (local != null) p.teleport(local);

        p.getInventory().clear();
        if (inventario != null) {
            p.getInventory().setContents(inventario);
        }

        p.setHealth(20);
        p.setFoodLevel(20);
        p.updateInventory();
    }

    public void eliminarJogador(UUID id) {
        jogadoresVivos.remove(id);
    }

    public int getTotalVivos() {
        return jogadoresVivos.size();
    }

    public Set<UUID> getJogadoresVivos() {
        return Collections.unmodifiableSet(jogadoresVivos);
    }

    public Set<UUID> getConfirmados()    { return Collections.unmodifiableSet(confirmados); }
    public int getTotalConfirmados()      { return confirmados.size(); }
    public Estado getEstado()             { return estado; }
    public void setEstado(Estado e)       { this.estado = e; }
    public TipoEvento getTipo()           { return tipo; }
    public UUID getMestreId()             { return mestreId; }
}