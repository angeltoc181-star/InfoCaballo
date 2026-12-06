package com.filips.infocaballo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class InfoCaballo extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void alTocarCaballo(PlayerInteractEntityEvent event) {
        // Evita que el mensaje salga dos veces (mano principal y secundaria)
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player jugador = event.getPlayer();

        // Verifica que el jugador esté agachado y la entidad sea un caballo (o burro/mula)
        if (!jugador.isSneaking()) return;
        if (!(event.getRightClicked() instanceof AbstractHorse caballo)) return;

        // Evita montarse al caballo al revisar sus stats
        event.setCancelled(true);

        // 1. Vida actual y máxima (cada corazón son 2 puntos de vida)
        double vidaActual = caballo.getHealth();
        double vidaMax = caballo.getAttribute(Attribute.MAX_HEALTH).getValue();

        // 2. Velocidad (multiplicar por ~42.16 convierte el valor interno a bloques/segundo)
        double velocidadInterna = caballo.getAttribute(Attribute.MOVEMENT_SPEED).getValue();
        double bloquesPorSegundo = velocidadInterna * 42.16;

        // 3. Salto (fórmula aproximada de Minecraft para altura en bloques)
        double fuerzaSalto = caballo.getJumpStrength();
        double alturaSalto = -0.1817584952 * Math.pow(fuerzaSalto, 3)
                           + 3.689713992 * Math.pow(fuerzaSalto, 2)
                           + 2.128599134 * fuerzaSalto
                           - 0.343930367;

        // Enviar mensajes al chat del jugador
        jugador.sendMessage(Component.text("=== Estadísticas del Caballo ===", NamedTextColor.GOLD));
        jugador.sendMessage(Component.text(String.format("❤ Vida: %.1f / %.1f (%.1f corazones)", vidaActual, vidaMax, vidaMax / 2), NamedTextColor.RED));
        jugador.sendMessage(Component.text(String.format("⚡ Velocidad: %.2f bloques/seg", bloquesPorSegundo), NamedTextColor.AQUA));
        jugador.sendMessage(Component.text(String.format("🦘 Salto: %.2f bloques de altura", alturaSalto), NamedTextColor.GREEN));
    }
}