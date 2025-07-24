package top.sizha.iceboat_hunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class Iceboat_hunt extends JavaPlugin implements Listener {
    private final List<UUID> checkedin_players = new ArrayList<>();
    private final Map<UUID,Boolean> player_char = new HashMap<>();
    private boolean matching = false;
    private boolean hit = false;
    private int timelimit = 0;
    private int round = 1;
    private boolean timerunning = false;
    private start_n_countdow counting;

    private boolean setting_door = false; // 是否正在设置东西
    private boolean setting_location = false;
    private final List<List<Location>> doorcornors = new ArrayList<>(2);
    private final List<Location> spawnlocations = new ArrayList<>(2);
    private int setting_what = -1;
    private Player setter = null;
    private List<Location> tempDoorcornor = new ArrayList<>(2);  // 临时门坐标
    private Location tempSpawnLocation = null;

    @Override
    public void onEnable() {
        counting = new start_n_countdow(this);
        getServer().getPluginManager().registerEvents(new hitlistener(this), this);
        getServer().getPluginManager().registerEvents(this, this);
        this.getCommand("icehunt_setstuff").setTabCompleter(new SetStuffTabCompleter());
        this.getCommand("icehunt_checkin").setExecutor(new icehunt_checkin());
        this.getCommand("icehunt_start").setExecutor(counting);
        this.getCommand("icehunt_terminate").setExecutor(new icehunt_terminate());
        this.getCommand("icehunt_checkinlist").setExecutor(new icehunt_checkinlist());
        this.getCommand("icehunt_setstuff").setExecutor(new icehunt_setstuff());
        getLogger().info("冰船逃杀正确加载!");
        // Plugin startup logic

    }
    public boolean getTimerunning(){
        return timerunning;
    }
    public void setTimerunning(boolean timerunning){
        this.timerunning = timerunning;
    }
    public void clearcheckin(){
        checkedin_players.clear();
    }
    public boolean isMatching(){
        return matching;
    }
    public void setMatching(boolean matching){
        this.matching = matching;
    }
    public List<List<Location>> getDoorcornors(){
        return doorcornors;
    }
    public List<Location> getSpawnlocations(){
        return spawnlocations;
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





    private class icehunt_checkin implements CommandExecutor {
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
                    announce(Bukkit.getPlayer(checkedin_players.get(0)).getName()+"是第一轮的追杀者");
                    Bukkit.getPlayer(checkedin_players.get(1)).sendMessage("§a你是逃脱者！");
                    announce(Bukkit.getPlayer(checkedin_players.get(1)).getName()+"是第一轮的逃脱者！");

                }
                return  true;
            }

        }

    }
    private class icehunt_checkinlist implements CommandExecutor{/// 检录列表
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if(!(sender instanceof Player)) {
            if (checkedin_players.isEmpty()) {
                getLogger().info("当前没有选手检录");
                return false;
            } else {
                getLogger().info("当前检录的玩家有:");
                for (UUID checkeduuid : checkedin_players) {
                    Player outplayer = Bukkit.getPlayer(checkeduuid);
                    getLogger().info("-" + outplayer.getName());
                }
                return true;
            }
        }
        if (checkedin_players.isEmpty()){
            for(Player player : Bukkit.getOnlinePlayers()){
                player.sendMessage(ChatColor.translateAlternateColorCodes('&',"&1&l<冰船逃杀>»»»&l &4当前没有选手检录"));
            }
            return false;
        }
        else{
            announce("&f当前检录的玩家有:");
            String out = "";
            for (UUID checkeduuid : checkedin_players){
                Player outplayer = Bukkit.getPlayer(checkeduuid);
                out = out+ "-"+outplayer.getName()+"\t";
            }
            announce(out);
            return true;
        }
    }
    }




    private class icehunt_setstuff implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (sender instanceof Player operator) {
                if (!sender.hasPermission("learn1.judge")) {
                    sender.sendMessage("§4你没有权限执行这个指令!");
                    return false;
                }
                if (setting_door || setting_location) {
                    sender.sendMessage("§4现在已在设置状态！请稍后");
                    if (setting_location) {
                        sender.sendMessage("spawn");
                        getLogger().info("spawn");
                    }
                    if (setting_door) {
                        sender.sendMessage("door");
                        getLogger().info("door");
                    }
                    getLogger().info(sender.getName() + "试图在设置目标时再次设置目标");
                    return false;
                }
                setter = ((Player) sender).getPlayer();
                if (args.length != 2) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4Invalid Usage"));
                    return false;
                }
                if (Objects.equals(args[0], "escaper")) {//setting_what 0=逃脱者的门  1=逃脱者的出生点  2=追杀者的门  3=追杀者的出生点
                    setter=((Player) sender).getPlayer();
                    switch (args[1]) {
                        case "door":
                            operator.sendMessage("§a请左右键分别点击逃脱者的门的两个角落方块");
                            setting_door = true;
                            setting_what = 0;
                            return true;
                        case "spawn":
                            operator.sendMessage("§a请点击逃脱者出生点脚下的方块");
                            setting_location = true;
                            setting_what = 1;
                            return true;
                    }
                } else if (Objects.equals(args[0], "hunter")) {
                    switch (args[1]) {
                        case "door":
                            operator.sendMessage("§a请左右键分别点击追杀者的门的两个角落方块");
                            setting_what = 2;
                            setting_door = true;
                            return true;
                        case "spawn":
                            operator.sendMessage("§a请点击逃脱者出生点脚下的方块");
                            setting_location = true;
                            setting_what = 3;
                            return true;

                    }

                }
                return false;
            }
            else {
                getLogger().info("这个指令只能玩家执行");
                return false;
            }
        }

    }
    public class SetStuffTabCompleter implements TabCompleter {
        @Override
        public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
            if (!command.getName().equalsIgnoreCase("icehunt_setstuff")) return null;

            List<String> completions = new ArrayList<>();

            if (args.length == 1) {
                completions.add("escaper");
                completions.add("hunter");
            } else if (args.length == 2) {
                if (args[0].equalsIgnoreCase("escaper") || args[0].equalsIgnoreCase("hunter")) {
                    completions.add("door");
                    completions.add("spawn");
                }
            }

            return completions;
        }
    }
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player operator = event.getPlayer();
        if (!(setting_door || setting_location)) {
            return;
        }
        // 检查玩家是否在目标设置模式
        if (event.getPlayer()!=setter) {
            return;
        }
        if (setting_what == 0 || setting_what == 2) {
            Block clickedBlock = event.getClickedBlock();
            if (clickedBlock == null) return;
            Location loc = clickedBlock.getLocation();

            if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
                tempDoorcornor.clear();
                tempDoorcornor.add(loc);
                operator.sendMessage("§a已记录第一个角落坐标: " + loc);
                event.setCancelled(true);
            } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                if (tempDoorcornor.size() < 1) {
                    operator.sendMessage("§c请先左键点击第一个角落！");
                    return;
                }
                tempDoorcornor.add(loc);
                operator.sendMessage("§a已记录第二个角落坐标: " + loc);

                switch (setting_what) {
                    case 0 -> {
                        if (doorcornors.size() < 1) doorcornors.add(new ArrayList<>());
                        doorcornors.set(0, new ArrayList<>(tempDoorcornor));
                        operator.sendMessage("§a逃脱者的门已设置完成！");
                    }
                    case 2 -> {
                        if (doorcornors.size() < 2) {
                            while (doorcornors.size() < 2) doorcornors.add(new ArrayList<>());
                        }
                        doorcornors.set(1, new ArrayList<>(tempDoorcornor));
                        operator.sendMessage("§a追杀者的门已设置完成！");
                    }
                }

                setting_what = -1;
                setting_door = false;
                tempDoorcornor.clear();
            }
        }
        if (setting_what == 1 || setting_what == 3) {
            if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
                Block clickedBlock = event.getClickedBlock();
                if (clickedBlock == null) return;
                Location clickedLocation = clickedBlock.getLocation();

                switch (setting_what) {
                    case 1 -> {
                        if (spawnlocations.size() < 1) spawnlocations.add(clickedLocation.add(0,1,0));
                        else spawnlocations.set(0, clickedLocation);
                        event.setCancelled(true);
                        operator.sendMessage("§a逃脱者出生点已设置完成！");
                    }
                    case 3 -> {
                        if (spawnlocations.size() < 2) {
                            while (spawnlocations.size() < 2) spawnlocations.add(null);
                        }
                        spawnlocations.set(1, clickedLocation.add(0,1,0));
                        event.setCancelled(true);
                        operator.sendMessage("§a追杀者出生点已设置完成！");
                    }
                }

                setting_what = -1;
                setting_location = false;
            }
        }
    }
    public class setstuff_tabcomplete implements TabCompleter {
        @Override
        public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
            List<String> suggestions = new ArrayList<>();
            if (args.length == 1) {
                suggestions.add("escaper");
                suggestions.add("hunter");
            } else if (args.length == 2) {
                if (args[0].equalsIgnoreCase("escaper") || args[0].equalsIgnoreCase("hunter")) {
                    suggestions.add("door");
                    suggestions.add("spawn");
                }
            }
            return suggestions;
        }
    }





    public class icehunt_terminate implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (sender.hasPermission("yy.judge")) {
                terminateGame(sender);
            } else {
                sender.sendMessage("§4你没有权限执行这个指令!");
                return false;
            }
            return true;
        }
    }
    public void terminateGame (CommandSender sender){
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        if (isMatching() || round==2) {
            setMatching(false);
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendTitle("§4冰船逃杀比赛已被" + sender.getName() + "终止！", "§4所有检录状态已重置，请裁判重新设置检录状态！", 10, 40, 10);
                player.playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                player.setGameMode(org.bukkit.GameMode.SPECTATOR);

            }
            checkedin_players.clear();
            player_char.clear();
            timelimit = 0;
            round=1;
            hit=false;
            getLogger().info("§4冰船逃杀比赛已被终止！");
        } else {
            sender.sendMessage("§4当前没有进行中的比赛！");
        }

    }




    public void announce (String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',"&1&l 冰船逃杀»»»&l"+message));
        }
    }
}
