package top.sizha.iceboat_hunt;

import org.bukkit.Bukkit;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.util.Vector;

import java.util.UUID;

public class hitlistener implements Listener {
    private final Iceboat_hunt plugin;

    public hitlistener(Iceboat_hunt plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void boatcollide(VehicleEntityCollisionEvent event) {
        if (!plugin.isMatching() || plugin.isHit()) {
            return;
        }

        Entity vehicle = event.getVehicle();
        Entity hitEntity = event.getEntity();

        if (vehicle instanceof Boat boat1 && boat1.getPassenger() instanceof Player player1
                && plugin.getCheckedinPlayers().contains(player1.getUniqueId())) {

            if (hitEntity instanceof Boat boat2 && boat2.getPassenger() instanceof Player player2
                    && plugin.getCheckedinPlayers().contains(player2.getUniqueId())) {

                plugin.getLogger().info(player1.getName() + " hit " + player2.getName());
                plugin.setHit(true);
            }
        }
    }
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.isMatching()) {
            return;
        }

        if ((plugin.isMatching() && !plugin.getTimerunning()) && plugin.getCheckedinPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            if (event.getPlayer().getVehicle() != null) {
                event.getPlayer().getVehicle().setVelocity(new Vector(0, 0, 0));
            }
        }
    }
}