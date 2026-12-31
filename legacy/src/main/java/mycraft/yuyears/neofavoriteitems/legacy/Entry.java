package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.io.File;
import java.util.Map;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.bootstrap.HookReport;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(
   guiFactory = "mycraft.yuyears.neofavoriteitems.legacy.Factory",
   modid = "neo_favorite_items",
   name = "Neo Favorite Items",
   version = ModVersion.VALUE,
   acceptedMinecraftVersions = "[1.12.2]",
   acceptableRemoteVersions = "*"
)
public final class Entry {
   static final String ID = "neo_favorite_items";
   static final String VERSION = ModVersion.VALUE;
   static volatile boolean remote;
   static SimpleNetworkWrapper network;

   @NetworkCheckHandler
   public boolean peer(Map<String, String> var1, Side var2) {
      if (var2 == Side.SERVER) {
         remote = VERSION.equals(var1.get(ID));
      }

      return true;
   }

   @EventHandler
   public void commands(FMLServerStartingEvent var1) {
      if (COMMUNITY_FEATURES) var1.registerServerCommand(new HookCommand());
   }

   @EventHandler
   public void start(FMLInitializationEvent var1) {
      File var2 = Loader.instance().getConfigDir();
      HookReport.start(var2.toPath().toAbsolutePath().getParent().resolve("logs"));
      if (COMMUNITY_FEATURES) MinecraftForge.EVENT_BUS.register(new HookCommand());
      Vault.init(var2);
      DeathGuard.init();
      MinecraftForge.EVENT_BUS.register(new DeathGuard());
      MinecraftForge.EVENT_BUS.register(new UseGuard());
      File var3 = new File(var2, "NFI/client.properties");
      boolean var4 = var3.isFile() && !new File(var2, "NFI/server/server-rules.toml").exists();
      boolean var5 = !new File(var2, "NFI/client/rendering.toml").exists();
      boolean var6 = !new File(var2, "NFI/client/logic.toml").exists();
      ConfigManager.getInstance().initialize(var2.toPath());
      if (var1.getSide() == Side.CLIENT) {
         Nfi.migrate(var3, var4, var5, var6);
      }

      network = NetworkRegistry.INSTANCE.newSimpleChannel("nfi_lock_v2");
      network.registerMessage(ServerLocks.Receive.class, ServerLocks.class, 0, Side.SERVER);
      network.registerMessage(ServerLocks.Client.class, ServerLocks.class, 0, Side.CLIENT);
      network.registerMessage(Rules.Receive.class, Rules.class, 1, Side.SERVER);
      network.registerMessage(Rules.Client.class, Rules.class, 1, Side.CLIENT);
      network.registerMessage(CreativePick.Receive.class, CreativePick.class, 2, Side.SERVER);
      if (var1.getSide() == Side.CLIENT) {
         new Nfi().init(var1);
      }

      System.out.println("[NFI] " + VERSION + " ready on " + var1.getSide());
   }
}
