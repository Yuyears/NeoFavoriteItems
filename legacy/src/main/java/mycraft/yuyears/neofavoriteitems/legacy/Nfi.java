package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.OverlayProfileConfig;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import mycraft.yuyears.neofavoriteitems.client.ClientInteractionFeedback;
import mycraft.yuyears.neofavoriteitems.client.NeoFavoriteItemsConfigScreen;
import mycraft.yuyears.neofavoriteitems.render.HotbarSlotLayout;
import mycraft.yuyears.neofavoriteitems.render.OverlayMaterialMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiContainerEvent.DrawForeground;
import net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent.Post;
import net.minecraftforge.client.event.GuiScreenEvent.MouseInputEvent.Pre;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.MouseInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class Nfi {
   public static final String ID = "neo_favorite_items";
   static final Logger LOG = LogManager.getLogger("NFI");
   final Sorting sorting = new Sorting();
   Favorites favorites;
   Settings options;
   static KeyBinding lock;
   static KeyBinding bypass;
   KeyBinding settings;
   private static long pressed;
   private final ClientLifecycle lifecycle = new ClientLifecycle(this);
   private final ClientInput input = new ClientInput(this);
   final EnderSlots ender = new EnderSlots();
   private long lastDeny;
   private static boolean remotePersist = true;
   private static int remoteDeath;
   private static final Method KEY_MODIFIER = modifierGetter();
   private static final ClassValue<Boolean> TERMINAL_EXTERNAL = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         String var2 = var1.getName();
         switch (var2) {
            case "ae2.client.gui.me.common.RepoSlot":
            case "ae2.container.slot.CraftingMatrixSlot":
            case "ae2.container.slot.CraftingTermSlot":
            case "ae2.container.slot.RestrictedInputSlot":
               return true;
            default:
               return false;
         }
      }
   };
   private static Field creativeSlot;
   private final ClientLockSync lockSync = new ClientLockSync();

   public static String lockName() {
      int var0 = lock == null ? 0 : lock.func_151463_i();
      switch (var0) {
         case 0:
            return "未绑定";
         case 29:
            return "左 Ctrl";
         case 39:
            return "分号键";
         case 42:
            return "左 Shift";
         case 54:
            return "右 Shift";
         case 56:
            return "左 Alt";
         case 157:
            return "右 Ctrl";
         case 184:
            return "右 Alt";
         default:
            return GameSettings.func_74298_c(var0);
      }
   }

   public static boolean lockHeld() {
      return held(lock);
   }

   public static boolean bypassHeld() {
      Policy var0 = Policy.client;
      if (rules().lockBehavior.allowBypassWithKey && var0.bypass != 2 && held(bypass)) {
         if (pressed == 0L) {
            pressed = System.nanoTime();
         }

         return var0.bypass == 0 || System.nanoTime() - pressed >= var0.delay * 1000000L;
      } else {
         pressed = 0L;
         return false;
      }
   }

   public static void commitRules(Policy var0, int var1) {
      commitRules(var0, var1, var1 < 0);
   }

   public static void commitRules(Policy var0, int var1, boolean var2) {
      Policy var3 = Policy.client;
      Policy var4 = new Policy();
      var4.from(var2 ? var0 : var3);
      if (var2) {
         System.arraycopy(var3.yes, 0, var4.yes, 0, 41);
         System.arraycopy(var3.no, 0, var4.no, 0, 41);
         System.arraycopy(var3.memory, 0, var4.memory, 0, 41);
      }

      if (var1 >= 0) {
         var4.yes[var1] = var0.yes[var1];
         var4.no[var1] = var0.no[var1];
         var4.memory[var1] = var0.memory[var1];
      }

      var4.trace = var0.trace;
      var4.handy = var0.handy;
      var4.autoReport(var0.autoReport());
      commit(var4);
   }

   public static void commit(Policy var0) {
      Nfi var1 = ClickGuard.active;
      if (var0.match != Policy.client.match) {
         Arrays.fill(var0.memory, null);
      } else {
         for (int var2 = 0; var2 < 41; var2++) {
            if (var0.memory[var2] != null) {
               var0.memory[var2] = Policy.client.memory[var2];
            }
         }
      }

      Policy.client.from(var0);
      if (var1.favorites.scope() == null) {
         Vault.write(Vault.root.resolve("client/defaults.bin"), 0L, Policy.client);
      }

      var1.refreshMirrors();
      var1.lifecycle.remember(false);
      var1.favorites.save();
      var1.sync();
   }

   void refreshMirrors() {
      this.lifecycle.refreshMirrors();
   }

   boolean capturingMouse() {
      return this.input.capturingMouse();
   }

   void applyMovedBits(long var1) {
      long var3 = (this.favorites.bits ^ var1) & 2199023255551L;

      for (this.favorites.bits = var1; var3 != 0L; var3 &= var3 - 1L) {
         this.sorting.change(this.favorites, Long.numberOfTrailingZeros(var3), this.options.sync && Minecraft.func_71410_x().func_71387_A());
      }
   }

   static void migrate(File var0, boolean var1, boolean var2, boolean var3) {
      Settings var4 = new Settings(var0);
      NeoFavoriteItemsConfig var5 = Rules.local();
      if (var1) {
         var5.general.lockEmptySlots = var4.empty;
         var5.lockBehavior.preventDrop = var4.drop;
         var5.lockBehavior.preventClick = var5.lockBehavior.preventSwap = var5.lockBehavior.preventShiftClick = var5.lockBehavior.preventDrag = var5.lockBehavior
            .preventQuickMove = var4.guard;
         ConfigManager.getInstance().saveServerConfig();
      }

      if (var3) {
         var5.feedback.playSoundFeedback = var4.sound;
      }

      if (var2) {
         OverlayProfileConfig var6 = var5.overlay.locked;
         var6.materialMode = OverlayMaterialMode.MATERIAL;
         var6.materialId = "preset:" + new String[]{"heart", "lock", "star", "mark", "border"}[var4.style];
         var6.scale = var4.style == 4 ? 1.0F : 0.5F;
         var5.overlay.lockedLayers = Collections.singletonList(var6.copy());
      }

      if (var2 || var3) {
         ConfigManager.getInstance().saveClientConfig();
      }
   }

   static boolean online() {
      Minecraft var0 = Minecraft.func_71410_x();
      return var0.field_71439_g != null && !var0.func_71387_A() && Entry.remote;
   }

   public static int death() {
      return online() ? remoteDeath : Vault.death;
   }

   public static boolean persist() {
      return online() ? remotePersist : Vault.persistent;
   }

   public static String status() {
      return online() ? (persist() ? "联机 · 双端保存" : "联机 · 客户端保存") : (Minecraft.func_71410_x().func_71387_A() ? "单人 · 内置服" : "本地保护");
   }

   public static void serverDraft(boolean var0, int var1) {
      if (online()) {
         remotePersist = var0;
         remoteDeath = var1;
      } else {
         Vault.storage(var0, Minecraft.func_71410_x().func_71401_C());
         Vault.death = var1;
         Vault.saveSettings();
      }
   }

   public static boolean mandatory(Policy.Action var0) {
      return online() && Rules.enforced(rules().lockBehavior, var0);
   }

   static void receive(Rules var0, MessageContext var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      var2.func_152344_a(() -> {
         if (var2.func_147114_u() == var1.netHandler && var0.snapshot != null) {
            CreativePick.Client.accept(var1.netHandler, var0);
            if (var0.accessories && ClickGuard.active != null) {
               ClickGuard.active.lockSync.enable(var1.netHandler);
            }

            if (!var2.func_71387_A()) {
               if (var0.supergiant) {
                  Batch.supergiantConnection = var1.netHandler;
               }

               if (var0.destinations) {
                  Batch.destinationConnection = var1.netHandler;
               }

               remotePersist = var0.persist;
               remoteDeath = var0.death;
               ServerConfigAccess.updateRules(var0.snapshot);
               ServerConfigAccess.receive(true, var0.edit, var0.snapshot);
            }
         }
      });
   }

   public static boolean hud() {
      return ClickGuard.active.options.hud;
   }

   public static boolean bogo() {
      return ClickGuard.active.options.sync;
   }

   public static void preferences(boolean var0, boolean var1) {
      Nfi var2 = ClickGuard.active;
      Settings var3 = var2.options;
      if (var3.hud != var0 || var3.sync != var1) {
         boolean var4 = var3.sync != var1;
         var3.hud = var0;
         var3.sync = var1;
         var3.save();
         if (var4) {
            long var5 = var2.favorites.mirrored;
            var2.refreshMirrors();
            if (var5 != var2.favorites.mirrored) {
               var2.favorites.save();
            }
         }
      }
   }

   static NeoFavoriteItemsConfig rules() {
      return ServerConfigAccess.rules();
   }

   public void init(FMLInitializationEvent var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      File var3 = new File(var2.field_71412_D, "config");
      PlatformFavoriteSupport.initializeClient(var2.field_71412_D.toPath());
      ConfigManager var4 = ConfigManager.getInstance();
      ServerConfigAccess.configureClient(() -> var2.field_71439_g != null && (var2.func_71387_A() || Entry.remote), () -> {
         if (var2.func_71387_A()) {
            ServerConfigAccess.receive(true, true, ServerRulesSnapshot.from(var4.getConfig()));
         } else {
            Entry.network.sendToServer(new Rules());
         }
      }, var2x -> {
         if (var2.func_71387_A()) {
            var2x.applyTo(var4.getConfig());
            var4.saveServerConfig();
            ServerConfigAccess.receive(true, true, var2x);
         } else {
            Rules var3x = new Rules(var2x, true);
            var3x.persist = remotePersist;
            var3x.death = remoteDeath;
            Entry.network.sendToServer(var3x);
         }
      });
      this.favorites = new Favorites(var3);
      Vault.loadDefaults();
      this.options = new Settings(new File(var3, "NFI/client.properties"));
      if (!COMMUNITY_FEATURES) this.options.sync = false;
      boolean var5 = this.sorting.available();
      lock = this.key("lock", 56);
      bypass = this.key("bypass", 15);
      this.settings = this.key("settings", 66);
      ClickGuard.active = this;
      MinecraftForge.EVENT_BUS.register(this);
      LOG.info("1.12.2 client ready (Forge events + click guard), BogoSorter present={}", var5);
   }

   private KeyBinding key(String var1, int var2) {
      KeyBinding var3 = new KeyBinding("nfi.key." + var1, var2, "nfi.category");
      ClientRegistry.registerKeyBinding(var3);
      return var3;
   }

   private static Method modifierGetter() {
      try {
         return KeyBinding.class.getMethod("getKeyModifier");
      } catch (NoSuchMethodException var1) {
         return null;
      }
   }

   static boolean held(KeyBinding var0) {
      int var1 = var0.func_151463_i();
      boolean var2 = var1 < 0
         ? var1 >= -100 && var1 + 100 < Mouse.getButtonCount() && Mouse.isButtonDown(var1 + 100)
         : var1 > 0 && var1 < 256 && Keyboard.isKeyDown(var1);
      if (var2 && KEY_MODIFIER != null) {
         try {
            KeyModifier var3 = (KeyModifier)KEY_MODIFIER.invoke(var0);
            return var3 == KeyModifier.NONE || var3.isActive();
         } catch (RuntimeException | ReflectiveOperationException var4) {
            return false;
         }
      } else {
         return var2;
      }
   }

   static Field field(Class<?> var0, String var1, String var2) throws NoSuchFieldException {
      try {
         return var0.getDeclaredField(var1);
      } catch (NoSuchFieldException var4) {
         return var0.getDeclaredField(var2);
      }
   }

   static int index(Slot var0) {
      if (var0 == null) {
         return -1;
      } else {
         Minecraft var1 = Minecraft.func_71410_x();
         if (var1.field_71439_g == null) {
            return -1;
         } else if (var0.getClass() != Slot.class) {
            if (var0.field_75224_c != var1.field_71439_g.field_71071_by && TERMINAL_EXTERNAL.get(var0.getClass())) {
               return -1;
            } else if (!var0.func_111238_b()) {
               return -1;
            } else {
               if (var0.getClass().getName().equals("net.minecraft.client.gui.inventory.GuiContainerCreative$CreativeSlot")) {
                  try {
                     if (creativeSlot == null) {
                        Field var4 = field(var0.getClass(), "field_148332_b", "slot");
                        var4.setAccessible(true);
                        creativeSlot = var4;
                     }

                     var0 = (Slot)creativeSlot.get(var0);
                  } catch (RuntimeException | ReflectiveOperationException var3) {
                     return -1;
                  }
               }

               return PlayerSlots.resolve(var0, var1.field_71439_g.field_71071_by);
            }
         } else if (!var0.func_111238_b()) {
            return -1;
         } else if (var0.field_75224_c != var1.field_71439_g.field_71071_by) {
            return AccessorySlots.custom() ? PlayerSlots.resolve(var0, var1.field_71439_g.field_71071_by) : -1;
         } else {
            int var2 = var0.getSlotIndex();
            return var2 >= 0 && var2 < 41 ? var2 : -1;
         }
      }
   }

   static Slot locate(GuiContainer var0, int var1, int var2) {
      int var3 = var1 - var0.getGuiLeft();
      int var4 = var2 - var0.getGuiTop();
      if (var0.field_147002_h == null) {
         return null;
      } else {
         for (Slot var6 : var0.field_147002_h.field_75151_b) {
            if (var6 != null) {
               int var7 = var3 - var6.field_75223_e;
               int var8 = var4 - var6.field_75221_f;
               if (var7 >= -1 && var7 < 17 && var8 >= -1 && var8 < 17 && var6.func_111238_b()) {
                  return var6;
               }
            }
         }

         return null;
      }
   }

   private Slot under(GuiContainer var1, int var2, int var3) {
      Minecraft var4 = Minecraft.func_71410_x();
      return locate(
         var1,
         var2 * var1.field_146294_l / Math.max(1, var4.field_71443_c),
         var1.field_146295_m - var3 * var1.field_146295_m / Math.max(1, var4.field_71440_d) - 1
      );
   }

   private void sound(float var1) {
      ClientInteractionFeedback.playToggleSound(var1);
   }

   void deny(Event var1) {
      if (var1 != null) {
         var1.setCanceled(true);
      }

      long var2 = System.nanoTime();
      if (var2 - this.lastDeny > 180000000L) {
         this.lastDeny = var2;
         ClientInteractionFeedback.playDeniedSound();
      }
   }

   static void restore(ServerLocks var0, MessageContext var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      var2.func_152344_a(() -> {
         Nfi var3 = ClickGuard.active;
         if (var2.func_147114_u() == var1.netHandler && var3 != null && var2.field_71439_g != null && !var3.lockSync.stale(var0.revision)) {
            var3.favorites.update(var2);
            var3.applyMovedBits(var0.bits);
            if (var0.extended && var3.lockSync.extensions) {
               var3.favorites.extra = var0.extra;
               if (var3.favorites.scope() != null) {
                  var0.extra.save(Vault.local(var3.favorites.scope()));
               }
            }

            Policy.client.from(var0.policy);
            var3.refreshMirrors();
            var3.favorites.save();
            var3.lockSync.restored(var0.revision);
            var3.sync();
         }
      });
   }

   void sync() {
      this.lockSync.sync(this);
   }

   long syncedRevision() {
      return this.lockSync.revision();
   }

   void set(int var1, boolean var2) {
      if (AccessorySlots.extra(var1)) {
         if (Batch.paired() && !this.lockSync.extensions) {
            Audit.log("对端尚未协商扩展饰品保护", false);
            this.deny(null);
         } else {
            AccessoryLocks var5 = this.favorites.extra.change(var1, var2);
            if (var5 != this.favorites.extra) {
               this.favorites.extra = var5;
               if (this.favorites.scope() != null) {
                  var5.save(Vault.local(this.favorites.scope()));
               }

               this.sync();
               ClientInteractionFeedback.toggled(var2);
               this.sound(var2 ? 1.35F : 0.95F);
            }
         }
      } else if (Favorites.bagMask(var1) != 0L) {
         if (this.favorites.locked(var1) != var2) {
            this.favorites.toggleBag(var1);
            this.sync();
            ClientInteractionFeedback.toggled(var2);
            this.sound(var2 ? 1.35F : 0.95F);
         }
      } else {
         long var3 = Favorites.mask(var1);
         if (var3 != 0L && this.favorites.locked(var1) != var2) {
            this.favorites.bits ^= var3;
            if (var1 < 41 && !var2) {
               Policy.client.reset(var1);
            } else if (var1 < 41) {
               Policy.client.remembers(var1, Minecraft.func_71410_x().field_71439_g.field_71071_by.func_70301_a(var1));
            }

            if (var1 < 41) {
               this.sorting.change(this.favorites, var1, this.options.sync && Minecraft.func_71410_x().func_71401_C() != null);
            }

            this.favorites.save();
            this.sync();
            ClientInteractionFeedback.toggled(var2);
            this.sound(var2 ? 1.35F : 0.95F);
         }
      }
   }

   @SubscribeEvent
   public void open(GuiOpenEvent var1) {
      this.input.reset();
      this.ender.reset(this.favorites);
   }

   @SubscribeEvent
   public void initScreen(Post var1) {
      if (var1.getGui() instanceof GuiContainer) {
         this.ender.init((GuiContainer)var1.getGui(), var1.getButtonList(), this.favorites);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void mouse(Pre var1) {
      if (var1.getGui() instanceof GuiContainer) {
         GuiContainer var2 = (GuiContainer)var1.getGui();
         int var3 = Mouse.getEventButton();
         if (var3 >= 0 && this.options.sync) {
            this.sync();
         }

         boolean var4 = Mouse.getEventButtonState();
         Minecraft var5 = Minecraft.func_71410_x();
         int var6 = Mouse.getEventX() * var2.field_146294_l / Math.max(1, var5.field_71443_c);
         int var7 = var2.field_146295_m - Mouse.getEventY() * var2.field_146295_m / Math.max(1, var5.field_71440_d) - 1;
         this.pointer(var1, var2, var6, var7, var3, var4, held(lock), bypassHeld(), Keyboard.isKeyDown(57), Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
      }
   }

   void pointer(Event var1, GuiContainer var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8, boolean var9, boolean var10) {
      this.input.pointer(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   boolean blocksKey(int var1, int var2) {
      return this.input.blocksKey(var1, var2);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void keyboard(net.minecraftforge.client.event.GuiScreenEvent.KeyboardInputEvent.Pre var1) {
      if (var1.getGui() instanceof GuiContainer) {
         if (!Keyboard.getEventKeyState()) {
            if (Keyboard.getEventKey() == bypass.func_151463_i()) {
               this.sync();
            }
         } else {
            int var2 = Keyboard.getEventKey();
            if (var2 > 0) {
               this.sync();
               if (!bypassHeld()) {
                  GuiContainer var3 = (GuiContainer)var1.getGui();
                  this.ender.prepare(var3, this.favorites);
                  Slot var4 = var3.getSlotUnderMouse();
                  if (var4 == null) {
                     var4 = this.under(var3, Mouse.getX(), Mouse.getY());
                  }

                  if (var4 != null && this.blocksKey(var2, this.ender.resolve(var4))) {
                     this.deny(var1);
                  }
               }
            }
         }
      }
   }

   void guardWorld() {
      this.input.guardWorld();
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void keys(KeyInputEvent var1) {
      this.sync();
      this.guardWorld();
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void buttons(MouseInputEvent var1) {
      this.guardWorld();
   }

   @SubscribeEvent
   public void tick(ClientTickEvent var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (var1.phase == Phase.START) {
         if (var2.field_71439_g == null || var2.field_71441_e == null) {
            pressed = 0L;
         }

         this.lifecycle.tick(var2);
         this.sync();
         this.guardWorld();
         this.input.start(var2);
      } else {
         this.input.end(var2);

         while (this.settings.func_151468_f()) {
            if (var2.field_71439_g != null && var2.field_71462_r == null) {
               var2.func_147108_a(new NeoFavoriteItemsConfigScreen(null));
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void draw(DrawForeground var1) {
      GuiContainer var2 = var1.getGuiContainer();
      if (var2.field_147002_h != null && Minecraft.func_71410_x().field_71439_g != null) {
         boolean var3 = held(lock);
         this.ender.prepare(var2, this.favorites);
         if (var3 || this.favorites.any()) {
            boolean var4 = bypassHeld();
            boolean var5 = var3 && rules().general.lockEmptySlots && !rules().general.autoUnlockEmptySlots;

            try (Markers var6 = new Markers(var2.getGuiLeft(), var2.getGuiTop())) {
               for (Slot var9 : var2.field_147002_h.field_75151_b) {
                  int var10 = this.ender.resolve(var9);
                  if (var10 >= 0) {
                     boolean var11 = this.favorites.locked(var10);
                     if (!var3 || !var11 && !var5 && !var9.func_75216_d()) {
                        if (var11) {
                           var6.lock(var9.field_75223_e, var9.field_75221_f, this.options.style, var4);
                        }
                     } else {
                        var6.preview(var9.field_75223_e, var9.field_75221_f, var11);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void hud(net.minecraftforge.client.event.RenderGameOverlayEvent.Post var1) {
      if (this.options.hud && this.favorites.bits != 0L && var1.getType() == ElementType.HOTBAR) {
         Minecraft var2 = Minecraft.func_71410_x();
         if (var2.field_71439_g != null && !var2.field_71439_g.func_175149_v() && !var2.field_71474_y.field_74319_N) {
            ScaledResolution var3 = var1.getResolution();
            boolean var4 = bypassHeld();

            try (Markers var5 = new Markers()) {
               for (int var7 = 0; var7 < 9; var7++) {
                  if (this.favorites.locked(var7)) {
                     var5.lock(HotbarSlotLayout.x(var3.func_78326_a(), var7), HotbarSlotLayout.y(var3.func_78328_b()), this.options.style, var4);
                  }
               }
            }
         }
      }
   }
}
