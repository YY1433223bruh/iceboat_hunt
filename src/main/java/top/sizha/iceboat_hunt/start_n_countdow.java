package top.sizha.iceboat_hunt;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collection;
import java.util.UUID;

public class start_n_countdow implements CommandExecutor {
    private final Iceboat_hunt plugin;
    private int timer = 0;


    public start_n_countdow(Iceboat_hunt plugin) {
        this.plugin = plugin; // 通过构造函数传入主类实例
    }


        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(command.getName().equalsIgnoreCase("start"))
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
                return true;
            }
            if(plugin.getCheckedinPlayers().size()<2){
                sender.sendMessage("§4检录的运动员人数不足！");
                plugin.getLogger().warning("有人试图在检录人数不足时开始比赛：");
                plugin.getLogger().warning(sender.getName());
            }
            startCountdown();
            plugin.setMatching(true);
            for(UUID plyrs : plugin.getCheckedinPlayers()){
                Bukkit.getPlayer(plyrs).getInventory().clear();
                Bukkit.getPlayer(plyrs).setGameMode(GameMode.ADVENTURE);
            }
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!plugin.isMatching()) { // 如果比赛结束或所有玩家完赛
                        this.cancel(); // 停止计时器
                        return;
                    }
                    switch (plugin.getRound()) {

                        case 1:
                            if (plugin.isHit()) {
                                for (Player player : Bukkit.getOnlinePlayers()) {
                                        player.sendTitle("§4第一轮比赛结束！！", "用时"+timer+"tick", 10, 40, 10);
                                        player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                                }
                                plugin.setTimelimit(timer);
                                plugin.getLogger().info("§5第一轮比赛结束！用时 " + timer + " tick");
                                plugin.setRound(2);
                                timer = 0;
                                plugin.setMatching(false);
                                plugin.setHit(false);
                                this.cancel();
                                break;
                            }
                        case 2:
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
                                plugin.setMatching(false);
                                this.cancel(); // 停止计时器
                            } else if (plugin.isHit()) {
                                plugin.setHit(false);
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
                                plugin.setTimelimit(timer);
                                plugin.getLogger().info("§5第二轮比赛结束！用时 " + timer + " tick");
                                plugin.setRound(1);
                                timer = 0;
                                plugin.setMatching(false);
                            }
                            break;
                    }
                    timer++;
                    if(plugin.getRound()==1){
                        for (UUID plyrs : plugin.getCheckedinPlayers()) {
                            Player player = Bukkit.getPlayer(plyrs);
                            player.setLevel(timer);
                        }
                    } else if(plugin.getRound()==2){
                        for (UUID plyrs : plugin.getCheckedinPlayers()) {
                            Player player = Bukkit.getPlayer(plyrs);
                            player.setLevel(plugin.getTimelimit()-timer);
                        }
                    }
                }
            }.runTaskTimer(plugin, 1L, 1L); // 每隔 1 tick 执行一次
            return true;
        }

    private void startCountdown() {
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        new BukkitRunnable() {
            int count = 3;

            @Override
            public void run() {
                if (count > 0) {
                    switch (plugin.getRound()) {
                        case 1:
                            for (Player player : players) {
                                if ((plugin.getRound() == 1 && plugin.getChar().get(player.getUniqueId())) || (plugin.getRound() == 2 && !plugin.getChar().get(player.getUniqueId()))) {
                                    player.sendTitle("§c" + count, "§4本轮你是追杀者！尽快追上另一位玩家！！", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                } else {
                                    player.sendTitle("§a" + count, "§2本轮你是逃跑者！尽可能躲避另一位玩家为自己争取时间！", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                    }
                                }
                        case 2:
                            for (Player player : players) {
                                if ((plugin.getRound() == 1 && plugin.getChar().get(player.getUniqueId())) || (plugin.getRound() == 2 && !plugin.getChar().get(player.getUniqueId()))) {
                                    player.sendTitle("§c" + count, "§4本轮你是追杀者！在经验条耗尽之前撞上另一位玩家！", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                } else {
                                    player.sendTitle("§a" + count, "§2本轮你是逃跑者！在经验条耗尽之前不要被另一位玩家撞上", 2, 20, 10);
                                    player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                                }
                            }


                            count--;
                    }
                } else if (count == 0) {
                    for (Player player : players) {
                        player.playSound(player, Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
                        player.sendTitle("§a开始！", "", 10, 20, 10);
                        if (plugin.getCheckedinPlayers().contains(player.getUniqueId())) {
                            player.setGameMode(GameMode.SURVIVAL);
                            player.clearActivePotionEffects();
                            player.getInventory().clear();
                        }
                    }
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // 使用主类实例作为任务调度器
    }
}