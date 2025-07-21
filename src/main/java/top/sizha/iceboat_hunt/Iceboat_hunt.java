package top.sizha.iceboat_hunt;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class Iceboat_hunt extends JavaPlugin {
    private final List<UUID> checkedin_players = new ArrayList<>();
    private final Map<UUID,Boolean> player_char = new HashMap<>();
    private boolean matching = false;
    private boolean hit = false;
    private int timelimit = 0;
    private int round = 1;
    private start_n_countdow counting;

    @Override
    public void onEnable() {
        counting = new start_n_countdow(this);
        getServer().getPluginManager().registerEvents(new hitlistener(this), this);
        this.getCommand("checkin_icehunt").setExecutor(new checkin_icehunt());
        this.getCommand("start_icehunt").setExecutor(counting);
        this.getCommand("terminate_icehunt").setExecutor(new terminate_icehunt());
        getLogger().info("冰船逃杀正确加载!");
        // Plugin startup logic

    }
    public boolean isMatching(){
        return matching;
    }
    public boolean setMatching(boolean matching){
        this.matching = matching;
        return this.matching;
    }
    public List<UUID> getCheckedinPlayers(){
        return checkedin_players;
    }
    public boolean isHit(){
        return hit;
    }
    public void setHit(boolean hit){
        this.hit = hit;
    }
    public int getTimelimit(){
        return timelimit;
    }
    public void setTimelimit(int timelimit){
        this.timelimit = timelimit;
    }
    public int getRound(){
        return round;
    }
    public void setRound(int round){
        this.round = round;
    }
    public Map<UUID,Boolean> getChar(){
        return player_char;
    }

    @Override
    public void onDisable() {
        getLogger().info("正在禁用冰船逃杀");
        // Plugin shutdown logic
    }
    private class checkin_icehunt implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
            if (args.length==0){
                sender.sendMessage("使用方法: /checkin <玩家ID>");
                return false;
            }
            Player targetPlayer = null;
            List<Player> targetPlayers = new ArrayList<>();
            sender.sendMessage(args[0]);

            if (args[0].startsWith("@")) {
                // 处理目标选择器
                if(!args[0].equalsIgnoreCase("@p")){
                    sender.sendMessage("只接受@p选择器！");
                    if(sender instanceof Player) {
                        getLogger().warning(sender.getName() + "试图使用除了@p以外的选择器！");
                    } else if (sender instanceof BlockCommandSender commandblock) {
                        Location a = commandblock.getBlock().getLocation();
                        getLogger().warning("一个位于"+a.getWorld()+"世界的"+a.getBlockX()+","+a.getBlockY()+","+a.getBlockZ()+"处的命令方块试图使用除了@p以外的选择器！");

                    }

                    return true;
                }
                List<Entity> entities = Bukkit.selectEntities(sender, args[0]);
                sender.sendMessage(entities.toString());
                for (Entity entity : entities) {
                    if (entity instanceof Player player) {
                        targetPlayer = player;
                    }
                }
            } else {
                // 普通玩家名字
                targetPlayer = Bukkit.getPlayer(args[0]);
                if (targetPlayer != null) {
                    targetPlayers.add(targetPlayer);
                }
            }
            if (targetPlayer==null){
                sender.sendMessage("目标玩家当前不在线！请检查输入的id是否正确！");
                return true;
            }
            if (checkedin_players.size()==2){
                sender.sendMessage("现在已达到项目检录人数上限");
                return true;
            }
            UUID targetUUID = targetPlayer.getUniqueId();
            if (checkedin_players.contains(targetUUID)){
                sender.sendMessage("目标玩家已检录过了");
                return true;
            }
            else{
                checkedin_players.add(targetUUID);

                sender.sendMessage("检录成功！");
                targetPlayer.sendMessage("你刚被冰船逃杀检录了！");
                targetPlayer.playSound(targetPlayer.getLocation(), Sound.BLOCK_BELL_USE, 1, 1);
                targetPlayer.sendMessage("开始比赛时你的物品栏会被清空！请前往存包处存放个人物品！");
                if (checkedin_players.size()==2){
                    player_char.put(checkedin_players.get(0),true);
                    player_char.put(checkedin_players.get(1),false);
                    Bukkit.getPlayer(checkedin_players.get(0)).sendMessage("§c你是追杀者！");
                    Bukkit.getPlayer(checkedin_players.get(1)).sendMessage("§a你是逃脱者！");

                }
                return  true;
            }

        }

    }
    private class terminate_icehunt implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (sender.hasPermission("yy.judge")) {
                if (isMatching()) {
                    setMatching(false);
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        checkedin_players.clear();
                        player_char.clear();
                        timelimit = 0;
                        round=1;
                        hit=false;
                        player.sendTitle("§4冰船逃杀比赛已被" + sender.getName() + "终止！", "§4所有检录状态已重置，请裁判重新设置检录状态！", 10, 40, 10);
                        player.playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                        player.setGameMode(org.bukkit.GameMode.SPECTATOR);

                    }
                    getLogger().info("§4冰船逃杀比赛已被终止！");
                } else {
                    sender.sendMessage("§4当前没有进行中的比赛！");
                }
            } else {
                sender.sendMessage("§4你没有权限执行这个指令!");
                return false;
            }
            return true;
        }
    }
}
