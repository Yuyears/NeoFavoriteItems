package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import mycraft.yuyears.neofavoriteitems.client.NeoFavoriteItemsConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.lwjgl.input.Mouse;

final class ClientInput {
   private final Nfi owner;
   private GuiContainer gesture;
   private int swallowed;
   private final Set<Integer> visited = new HashSet<>();
   private boolean adding;
   private int pending = -1;

   ClientInput(Nfi var1) {
      this.owner = var1;
   }

   boolean capturingMouse() {
      return this.gesture != null && this.gesture == Minecraft.func_71410_x().field_71462_r;
   }

   private void swallow(Event var1, int var2, boolean var3) {
      if (var3 && var2 >= 0 && var2 <= 2) {
         this.swallowed |= 1 << var2;
      }

      this.owner.deny(var1);
   }

   void paint(Slot var1) {
      int var2 = this.owner.ender.resolve(var1);
      if (var2 >= 0 && this.visited.add(var2)) {
         if (!this.adding || Nfi.rules().general.lockEmptySlots && !Nfi.rules().general.autoUnlockEmptySlots || var1.func_75216_d()) {
            this.owner.set(var2, this.adding);
         }
      }
   }

   void pointer(Event var1, GuiContainer var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8, boolean var9, boolean var10) {
      if (var5 >= 0 && var5 <= 2) {
         int var11 = 1 << var5;
         boolean var12 = (this.swallowed & var11) != 0;
         this.swallowed &= ~var11;
         if (!var6 && var12) {
            if (var5 == 0) {
               this.gesture = null;
            }

            var1.setCanceled(true);
            return;
         }
      }

      if (this.gesture == var2 && var5 == 0 && !var6) {
         this.gesture = null;
         var1.setCanceled(true);
      } else {
         this.owner.ender.prepare(var2, this.owner.favorites);
         this.owner.sync();
         if (Nfi.rules().lockBehavior.preventQuickMove
            && !var8
            && (var6 || Mouse.getEventDWheel() != 0)
            && this.owner.ender.batch(var3, var4, this.owner.favorites, var10)) {
            this.swallow(var1, var5, var6);
         } else {
            Slot var19 = Nfi.locate(var2, var3, var4);
            int var20 = this.owner.ender.resolve(var19);
            if (COMMUNITY_FEATURES && var6 && var5 == 1 && var7 && var20 >= 0 && var20 < 41 && this.owner.favorites.locked(var20)) {
               var1.setCanceled(true);
               if (Minecraft.func_71410_x().field_71439_g.field_71071_by.func_70445_o().func_190926_b()) {
                  this.pending = var20;
               }
            } else if (this.gesture == var2 && var5 == -1 && Mouse.isButtonDown(0)) {
               if (var7) {
                  this.paint(var19);
               }

               var1.setCanceled(true);
            } else if (var5 == 0 && var6 && var7 && var20 >= 0) {
               this.swallowed |= 1;
               this.gesture = var2;
               this.visited.clear();
               this.adding = !this.owner.favorites.locked(var20);
               this.paint(var19);
               var1.setCanceled(true);
            } else if (!var8) {
               if (var9
                  && (var5 == 0 || var5 == 1 && Batch.supergiant(var2.field_147002_h))
                  && !var7
                  && Batch.playerSlot(var2.field_147002_h, var19)
                  && COMMUNITY_FEATURES && Batch.enabled(var2)) {
                  if (Batch.nativeRegion(var2.field_147002_h)) {
                     if (this.owner.favorites.any() && Batch.supergiant(var2.field_147002_h)) {
                        if (var6 && !Batch.sendSupergiantRegion(var2, var19)) {
                           return;
                        }

                        if (var6) {
                           this.swallowed |= 1 << var5;
                        }

                        var1.setCanceled(true);
                     }

                     return;
                  }

                  if (ClickGuard.region(this.owner, var2.field_147002_h, var19)) {
                     if (var6 && !Policy.client.strict()) {
                        Batch.enqueue(this.owner, var2, var19);
                     } else if (var6) {
                        Audit.log("严格模式阻止单端整区转移", false);
                     }

                     var1.setCanceled(true);
                     if (var6) {
                        this.swallowed |= 1 << var5;
                     }

                     return;
                  }
               }

               if (!var9 || var5 != 0 && var5 != 1 || var7 || var20 >= 0 || !Batch.enabled(var2) || !Batch.inbound(var2.field_147002_h)) {
                  if (!var9 || var5 != 0 || var7 || !ClickGuard.bogoRegion(var2, var19)) {
                     if (var5 != 2
                        || PlayerSlots.socket(var20)
                        || !this.owner.sorting.available()
                        || !Batch.paired() && (!BogoClient.smart(this.owner.favorites) || this.owner.favorites.locked(var20))
                        || var2 instanceof GuiContainerCreative) {
                        boolean var13 = var5 >= 0 && var5 <= 2;
                        boolean var14 = var5 == -1 && (Mouse.isButtonDown(0) || Mouse.isButtonDown(1));
                        if (!var14 || ((this.swallowed & 1) == 0 || !Mouse.isButtonDown(0)) && ((this.swallowed & 2) == 0 || !Mouse.isButtonDown(1))) {
                           Minecraft var15 = Minecraft.func_71410_x();
                           boolean var16 = Mouse.getEventDWheel() != 0;
                           ClickType var17 = !var10 && !var16 ? (var14 ? ClickType.QUICK_CRAFT : ClickType.PICKUP) : ClickType.QUICK_MOVE;
                           boolean var18 = this.owner.favorites.locked(var20)
                              && (
                                 PlayerSlots.socket(var20)
                                    || Policy.client
                                       .block(
                                          Nfi.rules(),
                                          var20,
                                          var19,
                                          var17,
                                          var5,
                                          var15.field_71439_g.field_71071_by.func_70445_o(),
                                          Entry.remote && !var15.func_71387_A()
                                       )
                              );
                           if ((var13 || var14 || var16)
                              && (var18 || var9 && Nfi.rules().lockBehavior.preventQuickMove && ClickGuard.blockRegion(this.owner, var2.field_147002_h, var19))
                              )
                            {
                              if (var13 && !var6) {
                                 cancelDrag(var2);
                              }

                              Audit.log("玩家格 #" + var20 + " · " + var17 + " · " + var2.getClass().getName(), false);
                              this.swallow(var1, var5, var6);
                           } else {
                              if (var6 && var5 >= 0 && this.blocksKey(var5 - 100, var20)) {
                                 this.swallow(var1, var5, true);
                              }
                           }
                        } else {
                           var1.setCanceled(true);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void cancelDrag(GuiContainer var0) {
      try {
         Field var1 = Nfi.field(GuiContainer.class, "field_147007_t", "dragSplitting");
         var1.setAccessible(true);
         var1.setBoolean(var0, false);
         Field var2 = Nfi.field(GuiContainer.class, "field_147008_s", "dragSplittingSlots");
         var2.setAccessible(true);
         ((Set)var2.get(var0)).clear();
      } catch (RuntimeException | ReflectiveOperationException var3) {
      }
   }

   private boolean denies(int var1, Policy.Action var2, boolean var3) {
      return this.owner.favorites.locked(var1) && Policy.client.denies(var1, var2, var3, Nfi.online());
   }

   private boolean denyDrop(int var1) {
      return this.denies(var1, GuiScreen.func_146271_m() ? Policy.Action.THROW : Policy.Action.DROP, Nfi.rules().lockBehavior.preventDrop);
   }

   private boolean denySwap(int var1, int var2, Policy.Action var3) {
      boolean var4 = Nfi.rules().lockBehavior.preventSwap;
      return this.denies(var1, var3, var4) || this.denies(var2, var3, var4);
   }

   boolean blocksKey(int var1, int var2) {
      if (var1 == 0) {
         return false;
      } else {
         GameSettings var3 = Minecraft.func_71410_x().field_71474_y;
         if (var1 == var3.field_74316_C.func_151463_i() && this.denyDrop(var2)) {
            return true;
         } else if (var1 == var3.field_186718_X.func_151463_i() && this.denySwap(var2, 40, Policy.Action.OFF)) {
            return true;
         } else {
            for (int var4 = 0; var4 < 9; var4++) {
               if (var1 == var3.field_151456_ac[var4].func_151463_i() && this.denySwap(var2, var4, Policy.Action.SWAP)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   void guardWorld() {
      Minecraft var1 = Minecraft.func_71410_x();
      if (var1.field_71439_g != null && var1.field_71462_r == null && !Nfi.bypassHeld()) {
         int var2 = var1.field_71439_g.field_71071_by.field_70461_c;
         if (this.denyDrop(var2)) {
            this.consume(var1.field_71474_y.field_74316_C);
         }

         if (this.denySwap(var2, 40, Policy.Action.OFF)) {
            this.consume(var1.field_71474_y.field_186718_X);
         }
      }
   }

   void consume(KeyBinding var1) {
      while (var1.func_151468_f()) {
         this.owner.deny(null);
      }
   }

   void reset() {
      this.gesture = null;
      this.swallowed = 0;
      this.pending = -1;
      this.visited.clear();
   }

   void start(Minecraft var1) {
      if (this.gesture != null && (this.gesture != var1.field_71462_r || !Mouse.isButtonDown(0))) {
         this.gesture = null;
      }
   }

   void end(Minecraft var1) {
      if (this.pending >= 0) {
         int var2 = this.pending;
         this.pending = -1;
         if (var1.field_71439_g != null && var1.field_71462_r instanceof GuiContainer) {
            var1.field_71439_g.func_71053_j();
            var1.func_147108_a(new NeoFavoriteItemsConfigScreen(var2));
         }
      }
   }
}
