package oi.audit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
public final class ClientAudit implements ClientModInitializer {
 int ticks,stage,elapsed; boolean connected;
 boolean target=Boolean.getBoolean("oi.target");
 public void onInitializeClient(){ClientTickEvents.END_CLIENT_TICK.register(this::tick);}
 void cmd(Minecraft c,String s){c.getConnection().sendCommand(s);System.out.println("OI_COMMAND "+s);}
 int top(Minecraft c){return c.player.containerMenu==c.player.inventoryMenu?0:c.player.containerMenu.slots.size()-36;}
 int count(Minecraft c,int from,int to,Item material){int n=0;for(int i=from;i<to;i++){var item=c.player.containerMenu.getSlot(i).getItem();if(item.is(material))n+=item.getCount();}return n;}
 void shift(Minecraft c,int from,int to,Item material){for(int i=from;i<to;i++)if(c.player.containerMenu.getSlot(i).getItem().is(material)){c.gameMode.handleContainerInput(c.player.containerMenu.containerId,i,0,ContainerInput.QUICK_MOVE,c.player);return;}throw new AssertionError("missing item");}
 void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 void next(){stage++;elapsed=0;System.out.println("OI_STAGE "+stage);}
 void tick(Minecraft c){ticks++;c.options.pauseOnLostFocus=false;
 try{
 if(!connected&&ticks==100&&!(c.gui.screen() instanceof TitleScreen))c.gui.setScreen(new TitleScreen());
 if(!connected&&c.gui.screen() instanceof TitleScreen&&ticks>35){connected=true;String host="127.0.0.1:25596";ConnectScreen.startConnecting(c.gui.screen(),c,ServerAddress.parseString(host),new ServerData("OI audit",host,ServerData.Type.OTHER),false,null);}
 if(c.player==null||c.level==null||c.getConnection()==null||target)return;
 elapsed++;if(elapsed>850)throw new AssertionError("timeout stage "+stage);
 int top=top(c);
 switch(stage){
 case 0 -> {if(elapsed==60){cmd(c,"openinv OITarget");next();}}
 case 1 -> {if(top>0&&elapsed>25){check(count(c,0,top,Items.IRON_INGOT)==12,"online inventory");shift(c,0,top,Items.IRON_INGOT);next();}}
 case 2 -> {if(elapsed==25){check(count(c,top,top+36,Items.IRON_INGOT)==12,"online shift");cmd(c,"oiaudit 0");shift(c,top,top+36,Items.IRON_INGOT);next();}}
 case 3 -> {if(elapsed==25){check(count(c,0,top,Items.IRON_INGOT)==12,"online return");c.player.closeContainer();cmd(c,"oiaudit 1");next();}}
 case 4 -> {if(elapsed==100){cmd(c,"openender OITarget");next();}}
 case 5 -> {if(top==27&&elapsed>25){check(count(c,0,top,Items.GOLD_INGOT)==7,"offline ender");shift(c,0,top,Items.GOLD_INGOT);next();}}
 case 6 -> {if(elapsed==25){check(count(c,top,top+36,Items.GOLD_INGOT)==7,"offline ender shift");cmd(c,"oiaudit 2");c.player.closeContainer();next();}}
 case 7 -> {if(elapsed==60){cmd(c,"openender OITarget");next();}}
 case 8 -> {if(top==27&&elapsed>25){check(count(c,0,top,Items.GOLD_INGOT)==0,"offline ender reopen");c.player.closeContainer();next();}}
 case 9 -> {if(elapsed==60){cmd(c,"openinv OITarget");next();}}
 case 10 -> {if(top>0&&elapsed>25){check(count(c,0,top,Items.IRON_INGOT)==12,"offline inventory");shift(c,0,top,Items.IRON_INGOT);next();}}
 case 11 -> {if(elapsed==25){check(count(c,top,top+36,Items.IRON_INGOT)==12,"offline shift");cmd(c,"oiaudit 3");c.player.closeContainer();next();}}
 case 12 -> {if(elapsed==60){cmd(c,"openinv OITarget");next();}}
 case 13 -> {if(top>0&&elapsed>25){check(count(c,0,top,Items.IRON_INGOT)==0,"offline inventory reopen");c.player.closeContainer();next();}}
 case 14 -> {if(elapsed==60){cmd(c,"openinv OIViewer");next();}}
 case 15 -> {if(top>0&&elapsed>25){check(count(c,top,top+36,Items.IRON_INGOT)==12,"self inventory");c.player.closeContainer();cmd(c,"oiaudit 4");next();}}
 case 16 -> {if(elapsed==30){System.out.println("OI_CLIENT_DONE");c.stop();}}
 }
 }catch(Throwable e){e.printStackTrace();System.out.println("OI_CLIENT_FAIL");c.stop();}
 }
}
