package oi.audit;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
public final class AuditPlugin extends JavaPlugin implements Listener {
 public void onEnable(){
  getServer().getPluginManager().registerEvents(this,this);
  getCommand("oiaudit").setExecutor((sender,command,label,args)->{
   try{
    Player v=(Player)sender; Player t=Bukkit.getPlayerExact("OITarget");
    int stage=Integer.parseInt(args[0]);
    if(stage==0){require(t!=null,"target online");require(count(t,Material.IRON_INGOT)==0 && count(v,Material.IRON_INGOT)==12,"online transfer");}
    if(stage==1){require(t!=null && count(t,Material.IRON_INGOT)==12 && count(v,Material.IRON_INGOT)==0,"online return");t.saveData();t.kick(Component.text("Offline fixture"));}
    if(stage==2){require(t==null && count(v,Material.GOLD_INGOT)==7,"offline ender transfer");}
    if(stage==3){require(t==null && count(v,Material.IRON_INGOT)==12,"offline inventory transfer");}
    if(stage==4){require(count(v,Material.IRON_INGOT)==12 && count(v,Material.GOLD_INGOT)==7,"item conservation");getLogger().info("OI_PASS ALL_NATIVE_TESTS");}
    getLogger().info("OI_PASS STAGE_"+stage);
   }catch(Throwable e){getLogger().severe("OI_FAIL "+e);e.printStackTrace();}
   return true;
  });
 }
 static void require(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static int count(Player p,Material material){int n=0;for(ItemStack i:p.getInventory().getContents())if(i!=null&&i.getType()==material)n+=i.getAmount();return n;}
 @EventHandler public void onJoin(PlayerJoinEvent e){Player p=e.getPlayer();p.getInventory().clear();
 if(p.getName().equals("OITarget")){p.getInventory().setItem(0,new ItemStack(Material.IRON_INGOT,12));p.getEnderChest().clear();p.getEnderChest().setItem(0,new ItemStack(Material.GOLD_INGOT,7));getLogger().info("OI_TARGET_READY");}
 if(p.getName().equals("OIViewer")){p.setOp(true);getLogger().info("OI_VIEWER_READY");}
 }
}
