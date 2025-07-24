package top.sizha.iceboat_hunt;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Boat;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class start_n_countdow implements CommandExecutor {
    private final Iceboat_hunt plugin;
    private int timer = 0;


    public start_n_countdow(Iceboat_hunt plugin) {
        this.plugin = plugin; // 通过构造函数传入主类实例
    }


        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(command.getName().equalsIgnoreCase("icehunt_start"))
            if (!(sender instanceof Player)) {
                plugin.getLogger().info("命令方块或者后台执行了启动命令！"); // 调用主类的 getLogger()
                return false;
            }

            // 检查权限
            if (!sender.hasPermission("learn1.judge")) {
                sender.sendMessage("§4你没有权限执行这个指令!");
                return false;
            }

            if (plugin.getCheckedinPlayers().isEmpty()) { // 调用主类的变量
                sender.sendMessage("§4没有运动员检录！");
                plugin.getLogger().warning("试图在无人检录时开始比赛:");
                plugin.getLogger().warning(sender.getName());
                return false;
            }
            if(plugin.getCheckedinPlayers().size()<2){
                sender.sendMessage("§4检录的运动员人数不足！");
                plugin.getLogger().warning("有人试图在检录人数不足时开始比赛：");
                plugin.getLogger().warning(sender.getName());
                return false;
            }
            for(UUID plyrs : plugin.getCheckedinPlayers()){
                Bukkit.getPlayer(plyrs).getInventory().clear();
                Bukkit.getPlayer(plyrs).setGameMode(GameMode.ADVENTURE);
            }
            List<Location> cornorlist = plugin.getDoorcornors().getFirst();
            int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
            int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
            World world = cornorlist.get(0).getWorld();
            for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                    for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                        world.getBlockAt(x, y, z).setType(Material.GLASS);
                    }
                }
            }
            cornorlist = plugin.getDoorcornors().get(1);
            location1x = cornorlist.get(0).getBlockX(); location1y = cornorlist.get(0).getBlockY();
            location1z = cornorlist.get(0).getBlockZ();
            location2x = cornorlist.get(1).getBlockX(); location2y = cornorlist.get(1).getBlockY();
            location2z = cornorlist.get(1).getBlockZ();
            for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                    for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                        world.getBlockAt(x, y, z).setType(Material.GLASS);
                    }
                }
            }
            startCountdown();
            plugin.setMatching(true);
             // 每隔 1 tick 执行一次
            return true;
        }
    private void matchingtimer() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!plugin.isMatching() || !plugin.getTimerunning()) {
                    this.cancel();
                    return;
                }
                        for (UUID plyru : plugin.getCheckedinPlayers()) {
                            Player player = Bukkit.getPlayer(plyru);
                            // 检查玩家是否掉线
                            if (player == null || !player.isOnline()) {
                                plugin.terminateGame(Bukkit.getConsoleSender()); // 调用比赛终止逻辑
                                String playerName = Bukkit.getOfflinePlayer(plyru).getName();
                                if (playerName == null) {
                                    plugin.getLogger().warning("玩家 UUID: " + plyru + " 在比赛中掉线，比赛被终止。");
                                    plugin.announce("§4一名玩家在比赛中掉线，比赛被终止。");
                                } else {
                                    plugin.getLogger().warning("玩家 " + playerName + " 在比赛中掉线，比赛被终止。");
                                    plugin.announce("§4玩家 " + playerName + " 在比赛中掉线，比赛被终止。");
                                }
                                return;
                            }
                        }
                        if(plugin.isHit()) {
                            switch (plugin.getRound()) {
                                case 1:
                                    if (plugin.isHit()) {
                                        for (Player player : Bukkit.getOnlinePlayers()) {
                                            player.sendTitle("§4第一轮比赛结束！！", "用时" + timer + "tick", 10, 40, 10);
                                            player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                                            plugin.getLogger().info("§5第一轮比赛结束！用时 " + timer + " tick");
                                        }
                                        plugin.setTimelimit(timer);
                                        plugin.getLogger().info("§5第一轮比赛结束！用时 " + timer + " tick");
                                        plugin.setRound(2);
                                        plugin.getLogger().info("下一次启动将为第二回合");
                                        plugin.setTimerunning(false);
                                        timer = 0;
                                        List<Location> cornorlist = plugin.getDoorcornors().get(0);
                                        int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
                                        int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
                                        World world = cornorlist.get(0).getWorld();
                                        for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                            for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                                for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                                    world.getBlockAt(x, y, z).setType(Material.GLASS);
                                                }
                                            }
                                        }
                                        cornorlist = plugin.getDoorcornors().get(1);
                                        location1x = cornorlist.get(0).getBlockX(); location1y = cornorlist.get(0).getBlockY(); location1z = cornorlist.get(0).getBlockZ();
                                        location2x = cornorlist.get(1).getBlockX(); location2y = cornorlist.get(1).getBlockY(); location2z = cornorlist.get(1).getBlockZ();
                                        for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                            for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                                for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                                    world.getBlockAt(x, y, z).setType(Material.GLASS);
                                                }
                                            }
                                        }
                                        plugin.setMatching(false);
                                        plugin.setTimerunning(false);
                                        plugin.setHit(false);
                                        Bukkit.getPlayer(plugin.getCheckedinPlayers().getFirst()).teleport(plugin.getSpawnlocations().get(1).add(0,1,0));
                                        Bukkit.getPlayer(plugin.getCheckedinPlayers().get(1)).teleport(plugin.getSpawnlocations().get(0).add(0,1,0));
                                        this.cancel();

                                        break;
                                    }
                                case 2:
                                    if (plugin.isHit()) {
                                        plugin.getLogger().info("round2_初始逃脱胜利");
                                        for (UUID plyrs : plugin.getCheckedinPlayers()) {
                                            Player player = Bukkit.getPlayer(plyrs);
                                            if (plugin.getChar().get(plyrs)) {
                                                player.sendTitle("§4比赛结束！你输了！", "", 10, 40, 10);
                                                player.playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                                                player.setGameMode(GameMode.SPECTATOR);
                                            } else {
                                                player.sendTitle("§2比赛结束！你赢了！", "", 10, 40, 10);
                                                player.playSound(player, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
                                                player.setGameMode(GameMode.SPECTATOR);
                                            }
                                        }
                                        plugin.setTimelimit(0);
                                        plugin.setTimerunning(false);
                                        plugin.setHit(false);
                                        plugin.announce("§4比赛结束！获胜者为"+Bukkit.getPlayer(plugin.getCheckedinPlayers().get(0)).getName());
                                        plugin.getLogger().info("§4比赛结束！获胜者为"+Bukkit.getPlayer(plugin.getCheckedinPlayers().get(0)).getName());
                                        plugin.announce("第二回合用时"+timer+"tick");
                                        plugin.getLogger().info("§5第二轮比赛结束！用时 " + timer + " tick");
                                        plugin.setRound(1);
                                        plugin.getLogger().info("下一次启动为第一回合");
                                        List<Location> cornorlist = plugin.getDoorcornors().get(0);
                                        int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
                                        int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
                                        World world = cornorlist.get(0).getWorld();
                                        for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                            for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                                for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                                    world.getBlockAt(x, y, z).setType(Material.GLASS);
                                                }
                                            }
                                        }
                                        cornorlist = plugin.getDoorcornors().get(1);
                                        location1x = cornorlist.get(0).getBlockX(); location1y = cornorlist.get(0).getBlockY(); location1z = cornorlist.get(0).getBlockZ();
                                        location2x = cornorlist.get(1).getBlockX(); location2y = cornorlist.get(1).getBlockY(); location2z = cornorlist.get(1).getBlockZ();
                                        for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                            for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                                for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                                    world.getBlockAt(x, y, z).setType(Material.GLASS);
                                                }
                                            }
                                        }
                                        timer = 0;
                                        plugin.clearcheckin();
                                        plugin.setMatching(false);
                                        plugin.setHit(false);
                                    }
                                    break;
                                default:
                                    plugin.getLogger().info("yee");
                            }
                        }
                        timer++;
                        if(plugin.getRound()==1){
                            for (UUID plyrs : plugin.getCheckedinPlayers()) {
                                Player player = Bukkit.getPlayer(plyrs);
                                player.setLevel(timer);
                            }
                        } else if(plugin.getRound()==2){
                                if (timer > plugin.getTimelimit()) {
                                    for (UUID plyrs : plugin.getCheckedinPlayers()) {
                                        Player player = Bukkit.getPlayer(plyrs);
                                        if (plugin.getChar().get(plyrs)) {
                                            player.sendTitle("§2比赛结束！你赢了！", "", 10, 40, 10);
                                            player.playSound(player, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
                                            player.setGameMode(GameMode.SPECTATOR);
                                        } else {
                                            player.sendTitle("§4比赛结束！你输了！", "", 10, 40, 10);
                                            player.playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                                        }
                                    }
                                    plugin.getLogger().info("比赛结束！");
                                    plugin.setTimerunning(false);
                                    plugin.setMatching(false);
                                    plugin.setTimelimit(0);
                                    plugin.getLogger().info("§5第二轮比赛结束！用时 " + timer + " tick");
                                    plugin.setRound(1);
                                    plugin.getLogger().info("下一次启动为第一回合");
                                    plugin.announce("§4比赛结束！获胜者为"+Bukkit.getPlayer(plugin.getCheckedinPlayers().get(0)).getName());
                                    plugin.getLogger().info("§4比赛结束！获胜者为"+Bukkit.getPlayer(plugin.getCheckedinPlayers().get(0)).getName());
                                    plugin.announce("第二回合用时"+timer+"tick");
                                    plugin.announce("比赛结束！");
                                    timer = 0;
                                    plugin.clearcheckin();
                                    this.cancel(); // 停止计时器

                                }
                                for(UUID uuids:plugin.getCheckedinPlayers()){
                                    Player plyr = Bukkit.getPlayer(uuids);
                                    plyr.setLevel(plugin.getTimelimit()-timer);
                                }

                        }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
    private void startCountdown() {
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        World world = plugin.getSpawnlocations().getFirst().getWorld();

        Bukkit.getPlayer(plugin.getCheckedinPlayers().getFirst()).teleport(plugin.getSpawnlocations().get(0).add(0,1,0));
        Boat boat1 =(Boat) world.spawnEntity(plugin.getSpawnlocations().getFirst().add(0,0,0), EntityType.BOAT);
        boat1.addPassenger(Bukkit.getPlayer(plugin.getCheckedinPlayers().getFirst()));


        Bukkit.getPlayer(plugin.getCheckedinPlayers().get(1)).teleport(plugin.getSpawnlocations().get(1).add(0,2,0));
        Boat boat2 = (Boat) world.spawnEntity(plugin.getSpawnlocations().get(1).add(0,0,0),EntityType.BOAT );
        boat2.addPassenger(Bukkit.getPlayer(plugin.getCheckedinPlayers().get(1)));
        List<Player> titleto = new ArrayList<>(Bukkit.getOnlinePlayers());

        new BukkitRunnable() {
            int count = 10;

            @Override
            public void run() {
                for (Player player : titleto) {
                    if (!plugin.getCheckedinPlayers().contains(player.getUniqueId())) {
                        player.sendTitle("§c" + count, "冰船逃杀倒计时", 2, 20, 10);
                    }
                }
                switch (plugin.getRound()) {
                        case 1:
                            for (UUID player : plugin.getCheckedinPlayers()) {
                                Player p = Bukkit.getPlayer(player);
                                if (plugin.getChar().get(player)) {
                                    p.sendTitle("§c" + count, "§4本轮你是追杀者！尽快追上另一位玩家！！", 2, 20, 10);
                                    p.playSound(p, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                } else {
                                    p.sendTitle("§a" + count, "§2本轮你是逃脱者！尽可能躲避另一位玩家为自己争取时间！", 2, 20, 10);
                                    p.playSound(p, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                    }
                                }
                            for (Player player : titleto){
                                if(!plugin.getCheckedinPlayers().contains(player.getUniqueId())){
                                    player.sendTitle("§c"+count,"冰船逃杀倒计时",2,20,10);
                                }
                            }
                            break;
                        case 2:
                            for (Player player : players) {
                                if (!plugin.getChar().get(player.getUniqueId())) {
                                    player.sendTitle("§c" + count, "§4本轮你是追杀者！在经验条耗尽之前撞上另一位玩家！", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                } else {
                                    player.sendTitle("§a" + count, "§2本轮你是逃脱者！在经验条耗尽之前不要被另一位玩家撞上", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                }
                            }break;
                    }
                plugin.getLogger().info("倒计时: " + count);
                List<Location> cornorlist = plugin.getDoorcornors().getFirst();
                if(plugin.getRound()==1){
                    cornorlist = plugin.getDoorcornors().get(1);
                    if(count==3) {
                        for (Player player : players) {
                            if (plugin.getChar().get(player.getUniqueId())) {
                                player.sendTitle("§c" + count, "逃脱者出发!", 2, 20, 10);
                                player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
                                int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
                                World world = cornorlist.get(0).getWorld();
                                for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                    for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                        for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                            world.getBlockAt(x, y, z).setType(Material.AIR);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (count == 0) {
                        plugin.setTimerunning(true);
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                            player.sendTitle("§3出发！", "祝好运玩开心", 10, 20, 10);
                            cornorlist = plugin.getDoorcornors().get(0);
                            int location1x = cornorlist.get(0).getBlockX(); int location1y = cornorlist.get(0).getBlockY();
                            int location1z = cornorlist.get(0).getBlockZ();
                            int location2x = cornorlist.get(1).getBlockX(); int location2y = cornorlist.get(1).getBlockY();
                            int location2z = cornorlist.get(1).getBlockZ();
                            for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                    for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                        world.getBlockAt(x, y, z).setType(Material.AIR);
                                    }
                                }
                            }
                        }
                        this.cancel();
                        matchingtimer();
                    }
                }if(plugin.getRound()==1){
                    cornorlist = plugin.getDoorcornors().get(1);
                    if(count==3) {
                        for (Player player : players) {
                            if (plugin.getChar().get(player.getUniqueId())) {
                                player.sendTitle("§c" + count, "逃脱者出发!", 2, 20, 10);
                                player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
                                int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
                                World world = cornorlist.get(0).getWorld();
                                for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                    for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                        for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                            world.getBlockAt(x, y, z).setType(Material.AIR);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (count == 0) {
                        plugin.setTimerunning(true);
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                            player.sendTitle("§3出发！", "祝好运玩开心", 10, 20, 10);
                            cornorlist = plugin.getDoorcornors().get(0);
                            int location1x = cornorlist.get(0).getBlockX(); int location1y = cornorlist.get(0).getBlockY();
                            int location1z = cornorlist.get(0).getBlockZ();
                            int location2x = cornorlist.get(1).getBlockX(); int location2y = cornorlist.get(1).getBlockY();
                            int location2z = cornorlist.get(1).getBlockZ();
                            for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                    for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                        world.getBlockAt(x, y, z).setType(Material.AIR);
                                    }
                                }
                            }
                        }
                        this.cancel();
                        matchingtimer();
                    }
                } else if(plugin.getRound()==2){
                    cornorlist = plugin.getDoorcornors().get(0);
                    if(count==3) {
                        for (Player player : players) {
                            if (plugin.getChar().get(player.getUniqueId())) {
                                player.sendTitle("§c" + count, "逃脱者出发!", 2, 20, 10);
                                player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                int location1x = cornorlist.get(0).getBlockX(), location1y = cornorlist.get(0).getBlockY(), location1z = cornorlist.get(0).getBlockZ();
                                int location2x = cornorlist.get(1).getBlockX(), location2y = cornorlist.get(1).getBlockY(), location2z = cornorlist.get(1).getBlockZ();
                                World world = cornorlist.get(0).getWorld();
                                for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                    for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                        for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                            world.getBlockAt(x, y, z).setType(Material.AIR);
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (count == 0) {
                        plugin.setTimerunning(true);
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                            player.sendTitle("§3出发！", "祝好运玩开心", 10, 20, 10);
                            cornorlist = plugin.getDoorcornors().get(1);
                            int location1x = cornorlist.get(0).getBlockX(); int location1y = cornorlist.get(0).getBlockY();
                            int location1z = cornorlist.get(0).getBlockZ();
                            int location2x = cornorlist.get(1).getBlockX(); int location2y = cornorlist.get(1).getBlockY();
                            int location2z = cornorlist.get(1).getBlockZ();
                            for (int x = Math.min(location1x, location2x); x <= Math.max(location1x, location2x); x++) {
                                for (int y = Math.min(location1y, location2y); y <= Math.max(location1y, location2y); y++) {
                                    for (int z = Math.min(location1z, location2z); z <= Math.max(location1z, location2z); z++) {
                                        world.getBlockAt(x, y, z).setType(Material.AIR);
                                    }
                                }
                            }
                        }
                        this.cancel();
                        matchingtimer();
                    }
                }
                count--;
            }

        }.runTaskTimer(plugin, 0L, 20L);// 使用主类实例作为任务调度器
    }
}