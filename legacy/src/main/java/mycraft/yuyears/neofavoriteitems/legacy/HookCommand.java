package mycraft.yuyears.neofavoriteitems.legacy;

import mycraft.yuyears.neofavoriteitems.bootstrap.HookReport;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

public final class HookCommand extends CommandBase {
   public String func_71517_b() {
      return "nfi";
   }

   public String func_71518_a(ICommandSender var1) {
      return "/nfi hooks";
   }

   public int func_82362_a() {
      return 2;
   }

   public void func_184881_a(MinecraftServer var1, ICommandSender var2, String[] var3) {
      if (var3.length == 1 && "hooks".equalsIgnoreCase(var3[0])) {
         for (String var5 : HookReport.lines()) {
            var2.func_145747_a(new TextComponentString(var5));
         }
      } else {
         var2.func_145747_a(new TextComponentString(this.func_71518_a(var2)));
      }
   }

   @SubscribeEvent
   public void login(PlayerLoggedInEvent var1) {
      if (HookReport.degraded() && var1.player.func_70003_b(2, "gamemode")) {
         var1.player.func_145747_a(new TextComponentString("§c[NFI] 核心保护已降级，输入 /nfi hooks 查看详情。"));
      }
   }
}
