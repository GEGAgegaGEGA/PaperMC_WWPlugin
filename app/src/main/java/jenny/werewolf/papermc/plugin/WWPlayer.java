package jenny.werewolf.papermc.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;


import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Set;

public class WWPlayer {
    
    private ExamplePlugin plugin;
    private String name;
    private Role role;
    private Game game;
    private boolean isAlive = true, killed=false;

    private boolean isSpec=true;



    private WWPlayer votedFor = null;
    private int voteCount = 0;
    private int judgment=0;
    private WWPlayer target =null;


    private House house=null;
    




    //Chat related variables
    private Set<WWPlayer> privateChatPlayers; 
    private boolean privateChat=false;
    private Component privateChatPrefix=Component.text("");

    public WWPlayer(String name, Role role, ExamplePlugin plugin, Game game) {
        this.name = name;
        this.role = role;
        this.plugin = plugin;
        this.game = game;
    }
    public WWPlayer(String name, ExamplePlugin plugin, Game game) {
        this.name = name;
        this.plugin = plugin;
        this.game = game;
    }

    //only called on playing players. >:(
    //updates shit concerning the actual mc player
    public void updatePlayer(){
        Player player=Bukkit.getPlayerExact(getName());
        if(player==null)return;

        
        plugin.inventoryManager.toggleJudgment(playerasdf);
        if(game.getPhase()!=GamePhase.JUDGMENT)setJudgment(0);


        player.setRespawnLocation(getHouse().location,true);
        //on death and rejoins
        if(isSpec){
            setSpec(true);


        if(
            game.getPhase()==GamePhase.DEFENSE
            ||game.getPhase()==GamePhase.JUDGMENT
        ){
            if(plugin.sceneManager.getLocation("trial_audience")!=null){
                    Location l=plugin.sceneManager.getLocation("trial_audience").add(5,0,-1);
                    if(plugin.sceneManager.getLocation("trial_stage")!=null)
                                l.setDirection(plugin.sceneManager.getLocation("trial_stage").toVector().subtract(l.toVector()));
                            player.teleport(l);
                  }
        }    
        if(game.getPhase()==GamePhase.SENTENCE){
              if(plugin.sceneManager.getLocation("execution_audience")!=null)
                  player.teleport(plugin.sceneManager.getLocation("execution_audience"));
        }
            return;
        }
        //actually registers a death
        if(!isAlive){
            setSpec(true);
            //add to set of dead ppl
            game.dead.add(this);

            plugin.fakeTabManager.removeFakePlayerForEveryone(getName());
            plugin.fakeTabManager.addFakePlayerForEveryone(
                getName(),
                getName(),
            Component.text(getName(),NamedTextColor.GRAY),
            42
            );
            
        setPrivateChat(true);
        setPrivateChatPlayers(game.dead);
        setPrivateChatPrefix(Component.text("[DEAD]",NamedTextColor.GRAY));
         
        // game.aliveCount--;
            return;
        }
        
        if(game.getPhase()==GamePhase.DAWN
        ||game.getPhase()==GamePhase.DISCUSSION
        ||game.getPhase()==GamePhase.VOTING
        ||game.getPhase()==GamePhase.DUSK){
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (!viewer.equals(player)) {
                        viewer.showPlayer(plugin, player);
                    }
                }
            plugin.nameTagManager.showNameTag(player);
            if(getHouse().contains(player.getLocation()))player.teleport(getHouse().tpout);


            return;
        }
        if(
        game.getPhase()==GamePhase.NIGHT
        ||game.getPhase()==GamePhase.POST_NIGHT){

            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if(game.getWWPlayer(viewer.getName()).isSpec)continue;
                if(getRole().werewolf&&game.getWWPlayer(viewer.getName()).getRole().werewolf)continue;
                if (!viewer.equals(player)) {
                    viewer.hidePlayer(plugin, player);
                }
            }
            
                        player.setInvisible(true);
                        
                        player.setCollidable(false);
                        plugin.nameTagManager.hideNameTag(player);
            if(getRole().werewolf&&plugin.sceneManager.getLocation("wolf_den")!=null)player.teleport(plugin.sceneManager.getLocation("wolf_den"));
            else if(!getHouse().contains(player.getLocation()))player.teleport(getHouse().location);


            return;
        }
        if(
            game.getPhase()==GamePhase.DEFENSE
            ||game.getPhase()==GamePhase.JUDGMENT
        ){
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (!viewer.equals(player)) {
                        viewer.showPlayer(plugin, player);
                    }
                }
            if(game.getSentenced()!=null&&getName().equals(game.getSentenced().getName())){
                
                    if(plugin.sceneManager.getLocation("trial_stage")!=null)
                            player.teleport(plugin.sceneManager.getLocation("trial_stage"));
                    
                      plugin.nameTagManager.showNameTag(player);
            }else{
                
                    Bukkit.getScheduler().runTask(plugin, () -> plugin.hideHand(player));
        
                  if(plugin.sceneManager.getLocation("trial_audience")!=null){
                    Location l=plugin.sceneManager.getLocation("trial_audience").add(5,0,-1);
                    if(plugin.sceneManager.getLocation("trial_stage")!=null)
                                l.setDirection(plugin.sceneManager.getLocation("trial_stage").toVector().subtract(l.toVector()));
                            player.teleport(l);
                  }
                    //   player.setInvisible(true);
                      
                    //   player.setCollidable(false);
                      plugin.nameTagManager.hideNameTag(player);
                            if(getJudgment()<0){
                              plugin.inventoryManager.toggleJudgmentEnchant(player, 7);
                            }else if(getJudgment()>0){
                              plugin.inventoryManager.toggleJudgmentEnchant(player, 8);
                            }
            }


            return;
        }
        if(game.getPhase()==GamePhase.SENTENCE){
              if(plugin.sceneManager.getLocation("execution_audience")!=null)
                  player.teleport(plugin.sceneManager.getLocation("execution_audience"));
                  
                    plugin.nameTagManager.hideNameTag(player);
                    for(Player viewer: Bukkit.getServer().getOnlinePlayers()){
                        viewer.hidePlayer(plugin, player);
                    }
          }

        
    }

    private void setSpec(boolean b){
        
        Player player=Bukkit.getPlayerExact(getName());
        isSpec=b;
        if(isSpec){
                if(player.getName().equals(getName())){
                    player.setAllowFlight(true);
                    player.setFlying(true);

                    player.setInvulnerable(true);
                    player.setInvisible(true);
                    player.setCanPickupItems(false);
                    player.setCollidable(false);
                    player.setSilent(true);

                    plugin.nameTagManager.hideNameTag(player);
                    // player.getInventory().clear();
                    for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (!viewer.equals(player)) {
                        viewer.hidePlayer(plugin, player);
                    }
                }
                }
            
        }else{
                if(player.getName().equals(getName())){
                    player.setAllowFlight(false);
                    player.setFlying(false);

                    player.setInvulnerable(false);
                    player.setInvisible(false);
                    player.setCanPickupItems(true);
                    player.setCollidable(true);
                    player.setSilent(false);
                    // player.getInventory().clear();
                    for (Player viewer : Bukkit.getOnlinePlayers()) {
                        if (!viewer.equals(player)) {
                            viewer.showPlayer(plugin, player);
                        }
                    }
                }
            
        }
    }





    public String getName() {
        return name;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setHouse(House h){
        house=h;
    }

    public House getHouse(){
        return house;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAlive() {
        return isAlive;
    }
    public boolean killed(){
        return killed;
    }
    public void kill(){
        
        
        for(Player player : Bukkit.getServer().getOnlinePlayers()){
            if(player.getName().equals(getName())){
                
                player.setAllowFlight(true);
                player.setFlying(true);

                player.setInvulnerable(true);
                player.setInvisible(true);
                player.setCanPickupItems(false);
                player.setCollidable(false);
                player.setSilent(true);
                // player.getInventory().clear();
            }
        }
        
        killed=true;
    }
    
  
    public void setJudgment(int j){
        judgment=j;
    }
    public int getJudgment(){
        return judgment;
    }

    public void setTarget(WWPlayer target) {
        this.target = target;
    }
    
    public WWPlayer getTarget() {
        return target;
    }

    public void setVotedFor(WWPlayer votedFor) {
        this.votedFor = votedFor;
    }
    public WWPlayer getVotedFor() {
        return this.votedFor;
    }
    
    public void clearVotes() {
        this.voteCount = 0;
    }

    public void addVote() {
        this.voteCount++;
    }

    public void removeVote() {
        this.voteCount--;
    }
    public int getVote() {
        return this.voteCount;
    }
    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public boolean getPrivateChat(){
        return privateChat;
    }
    public void setPrivateChat(boolean b){
        privateChat=b;
    }
    public void setPrivateChatPlayers(Set<WWPlayer> s){
        privateChatPlayers=s;
    }
    public Set<WWPlayer> getPrivateChatPlayers(){
        return privateChatPlayers;
    }
    public void setPrivateChatPrefix(Component c){
        privateChatPrefix=c;

    }
    public Component getPrivateChatPrefix(){
        return privateChatPrefix;
    }
}
