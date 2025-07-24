package top.sizha.iceboat_hunt;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Set;
import java.util.UUID;

public class FreezeListener implements Listener {

    private final Set<UUID> frozenPlayers;

    public FreezeListener(Set<UUID> frozenPlayers) {
        this.frozenPlayers = frozenPlayers;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (frozenPlayers.contains(event.getPlayer().getUniqueId())) {
            // 阻止位置移动（允许看向方向变化）
            if (event.getFrom().getX() != event.getTo().getX()
                    || event.getFrom().getY() != event.getTo().getY()
                    || event.getFrom().getZ() != event.getTo().getZ()) {
                event.setCancelled(true);
            }
        }
    }
}