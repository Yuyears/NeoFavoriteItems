package mycraft.yuyears.neofavoriteitems.legacy;
import java.util.*;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;

/** Only split known AE player groups. Never issue a raw region packet to a server without NFI. */
final class Batch {
    static boolean sending;
    static boolean paired(){return Minecraft.func_71410_x().func_71387_A()||Entry.remote;}
    static boolean hasServerHook(Container c){
        try{return c.getClass().getField("nfi151$region")!=null;}
        catch(Exception e){return false;}
    }
    // Server support is connection-specific. A matching 1.5.2 version alone
    // cannot distinguish servers released before the Supergiant adapter.
    static Object supergiantConnection,destinationConnection;
    static boolean inbound(Container c){
        Minecraft mc=Minecraft.func_71410_x();
        return paired()&&(mc.func_71387_A()||destinationConnection!=null&&destinationConnection==mc.func_147114_u())
            &&supergiant(c)&&Transfer.aeDestinations(c);
    }
    static boolean supergiant(Container c){
        for(Class<?> k=c.getClass();k!=null;k=k.getSuperclass())
            if(k.getName().equals("ae2.container.AEBaseContainer"))return true;
        return false;
    }
    static boolean nativeRegion(Container c){
        if(!paired()||!hasServerHook(c))return false;
        Minecraft mc=Minecraft.func_71410_x();
        return !supergiant(c)||mc.func_71387_A()||
            (supergiantConnection!=null&&supergiantConnection==mc.func_147114_u());
    }
    static boolean playerSlot(Container c,Slot s){
        if(Transfer.aePlayer(s))return true;
        if(s==null||!supergiant(c))return false;
        Minecraft mc=Minecraft.func_71410_x();
        return mc.field_71439_g!=null&&s.field_75224_c==mc.field_71439_g.field_71071_by
            &&s.getSlotIndex()>=0&&s.getSlotIndex()<36;
    }
    static boolean inGroup(Slot anchor,Slot candidate){
        if(Transfer.aePlayer(anchor))return candidate.getClass()==anchor.getClass();
        int i=candidate.getSlotIndex();
        return candidate.field_75224_c==anchor.field_75224_c&&i>=0&&i<36
            &&(i<9)==(anchor.getSlotIndex()<9);
    }
    static boolean enabled(GuiContainer g){
        if(supergiant(g.field_147002_h)){
            for(Class<?> k=g.getClass();k!=null;k=k.getSuperclass())
                if(k.getName().equals("ae2.client.gui.AEBaseGui"))return true;
            return false;
        }
        for(Class<?> k=g.getClass();k!=null;k=k.getSuperclass())if(k.getName().equals("appeng.client.gui.AEBaseGui")){
            try{Method m=k.getDeclaredMethod("enableSpaceClicking");m.setAccessible(true);return Boolean.TRUE.equals(m.invoke(g));}
            catch(Exception ex){return false;}
        }
        return false;
    }
    // Handle the actual press once before BogoSorter or another input
    // subscriber consumes it. Use AE's own window-aware action sender.
    static boolean sendSupergiantRegion(GuiContainer g,Slot slot){
        if(!supergiant(g.field_147002_h))return false;
        try{
            Class<?> gui=Class.forName("ae2.client.gui.AEBaseGui");
            Class<?> action=Class.forName("ae2.helpers.InventoryAction");
            Method send=gui.getDeclaredMethod("sendInventoryAction",action,int.class);
            send.setAccessible(true);
            send.invoke(g,action.getField("MOVE_REGION").get(null),slot.field_75222_d);
            return true;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
            Audit.log("AE2S 整区快捷键适配异常",true,ex);
            return false;
        }
    }
    private static final class Move {
        final Slot slot;final ItemStack before;
        Move(Slot s){slot=s;before=s.func_75211_c().func_77946_l();}
    }
    private static GuiContainer gui;
    private static int window,wait;
    private static Move pending;
    private static final Deque<Move> moves=new ArrayDeque<>();
    private static void reset(){moves.clear();pending=null;gui=null;}
    static void enqueue(Nfi n,GuiContainer g,Slot anchor){
        if(gui!=null||!Minecraft.func_71410_x().field_71439_g.field_71071_by.func_70445_o().func_190926_b())return;
        for(Slot s:g.field_147002_h.field_75151_b)if(inGroup(anchor,s)){
            int i=n.ender.resolve(s);
            if(i<0||i>=36){reset();return;}
            if(!n.favorites.locked(i)&&s.func_75216_d()&&s.func_82869_a(Minecraft.func_71410_x().field_71439_g))moves.addLast(new Move(s));
        }
        if(!moves.isEmpty()){gui=g;window=g.field_147002_h.field_75152_c;}
    }
    static void tick(Nfi n,Minecraft m){
        if(gui==null)return;
        if(m.field_71462_r!=gui||m.field_71439_g==null||m.field_71439_g.field_71070_bA!=gui.field_147002_h||
            gui.field_147002_h.field_75152_c!=window||Policy.client.strict()||nativeRegion(gui.field_147002_h)||
            !m.field_71439_g.field_71071_by.func_70445_o().func_190926_b()){reset();return;}
        if(pending!=null){
            ItemStack now=pending.slot.func_75211_c();
            if(ItemStack.func_77989_b(now,pending.before)){if(++wait>=40)reset();return;}
            if(!now.func_190926_b()){reset();return;}
            pending=null;
        }
        while(!moves.isEmpty()){
            Move move=moves.removeFirst();Slot s=move.slot;
            int i=n.ender.resolve(s);
            if(i<0||n.favorites.locked(i)||!s.func_82869_a(m.field_71439_g))continue;
            if(gui.field_147002_h.func_75139_a(s.field_75222_d)!=s||!ItemStack.func_77989_b(move.before,s.func_75211_c())){reset();return;}
            pending=move;wait=0;sending=true;
            try{m.field_71442_b.func_187098_a(window,s.field_75222_d,0,ClickType.QUICK_MOVE,m.field_71439_g);}
            finally{sending=false;}
            return;
        }
        reset();
    }
}
