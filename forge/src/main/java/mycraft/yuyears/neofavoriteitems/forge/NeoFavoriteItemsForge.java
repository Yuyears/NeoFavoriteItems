
package mycraft.yuyears.neofavoriteitems.forge;

import com.mojang.blaze3d.platform.InputConstants;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.client.NeoFavoriteItemsConfigScreen;
import mycraft.yuyears.neofavoriteitems.DebugLogger;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsMod;
import mycraft.yuyears.neofavoriteitems.ClientPlatformSupport;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.forge.render.ForgeOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;



@Mod(NeoFavoriteItemsMod.MOD_ID)
public class NeoFavoriteItemsForge {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NeoFavoriteItemsMod.MOD_ID);
    public static final RegistryObject<SoundEvent> FEEDBACK_SOUND = SOUNDS.register("feedback",
        () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "feedback")));

    public NeoFavoriteItemsForge() {
        NeoFavoriteItemsMod.getInstance().initialize();
        ConfigManager.getInstance().initialize(FMLLoader.getGamePath().resolve("config"));
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        if (FMLLoader.getDist().isClient()) {
            new ClientEvents(modBus);
        }
        ForgeFavoriteNetworking.registerPackets();
        SOUNDS.register(modBus);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        PlatformFavoriteSupport.initializeServer(
            event.getServer().getServerDirectory().toPath(),
            event.getServer().getWorldPath(LevelResource.ROOT),
            false
        );
        NeoFavoriteItemsMod.getInstance().onServerInitialize();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        PlatformFavoriteSupport.onServerStopping(event.getServer().getPlayerList().getPlayers());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        PlatformFavoriteSupport.onPlayerLoggedIn(event.getEntity(), ForgeFavoriteNetworking::sendFullSync);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PlatformFavoriteSupport.onPlayerLoggedOut(event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        PlatformFavoriteSupport.onPlayerCloned(
            event.getOriginal(),
            event.getEntity(),
            event.isWasDeath(),
            ForgeFavoriteNetworking::sendFullSync
        );
    }

    public static boolean isBypassKeyHeld() {
        return ClientEvents.isBypassKeyHeld();
    }

    public static boolean isLockOperationKeyHeld() {
        return ClientEvents.isLockOperationKeyHeld();
    }

    public static void showSlotToggleMessage(LogicalSlotIndex slot) {
        ClientPlatformSupport.showSlotToggleMessage(slot);
    }

    private static final class ClientEvents {
        private static net.minecraft.client.KeyMapping lockOperationKey;
        private static net.minecraft.client.KeyMapping bypassLockKey;
        private static net.minecraft.client.KeyMapping configUiKey;
        private static boolean lastLoggedLockOperationKeyState;
        private static boolean lastLoggedBypassLockKeyState;
        private ForgeOverlayRenderer overlayRenderer;

        ClientEvents(net.minecraftforge.eventbus.api.IEventBus modBus) {
            modBus.addListener(this::clientSetup);
            modBus.addListener(this::registerKeyBindings);
            modBus.addListener(this::addGuiOverlayLayers);
            MinecraftForge.EVENT_BUS.register(this);
        }

        private void clientSetup(final FMLClientSetupEvent event) {
            NeoFavoriteItemsMod.getInstance().onClientInitialize();
            ForgeFavoriteNetworking.configureClient();

            var gameDirectory = FMLLoader.getGamePath();
            ClientPlatformSupport.initializeClient(gameDirectory, false);

            // 初始化Overlay渲染器
            overlayRenderer = new ForgeOverlayRenderer();
        }

        private void registerKeyBindings(final RegisterKeyMappingsEvent event) {
            lockOperationKey = new net.minecraft.client.KeyMapping(
                NeoFavoriteItemsConstants.LOCK_OPERATION_KEY_ID,
                NeoFavoriteItemsConstants.DEFAULT_LOCK_OPERATION_KEY_CODE,
                NeoFavoriteItemsConstants.KEY_CATEGORY
            );
            bypassLockKey = new net.minecraft.client.KeyMapping(
                NeoFavoriteItemsConstants.BYPASS_LOCK_KEY_ID,
                NeoFavoriteItemsConstants.DEFAULT_BYPASS_LOCK_KEY_CODE,
                NeoFavoriteItemsConstants.KEY_CATEGORY
            );
            configUiKey = new net.minecraft.client.KeyMapping(
                NeoFavoriteItemsConstants.CONFIG_UI_KEY_ID,
                NeoFavoriteItemsConstants.DEFAULT_CONFIG_UI_KEY_CODE,
                NeoFavoriteItemsConstants.KEY_CATEGORY
            );

            event.register(lockOperationKey);
            event.register(bypassLockKey);
            event.register(configUiKey);
            DebugLogger.debug("Registered Forge keybindings: lockOperation default=LEFT_ALT, bypass default=LEFT_CONTROL");
        }

        private void addGuiOverlayLayers(final RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "hotbar_favorites",
                (gui, guiGraphics, partialTick, width, height) -> {
                    if (overlayRenderer != null) {
                        overlayRenderer.renderHotbarOverlays(guiGraphics);
                    }
                }
            );
        }

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                var minecraft = Minecraft.getInstance();
                ClientPlatformSupport.reloadClientConfigIfChanged();
                while (configUiKey != null && configUiKey.consumeClick()) {
                    NeoFavoriteItemsConfigScreen.open(minecraft);
                }
                if (minecraft.player != null) {
                    logKeyStatesIfChanged();
                }
                ClientPlatformSupport.synchronizeClientPersistence(minecraft, ForgeFavoriteNetworking.isServerPresent());
            }
        }

        public static boolean isBypassKeyHeld() {
            return isKeyHeld(bypassLockKey);
        }

        public static boolean isLockOperationKeyHeld() {
            return isKeyHeld(lockOperationKey);
        }

        private static boolean isKeyHeld(net.minecraft.client.KeyMapping keyMapping) {
            if (keyMapping == null) {
                return false;
            }

            InputConstants.Key key = keyMapping.getKey();
            if (key == null || key == InputConstants.UNKNOWN) {
                return false;
            }
            if (key.getType() != InputConstants.Type.KEYSYM) {
                return keyMapping.isDown();
            }

            var minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.getWindow() == null) {
                return false;
            }
            return InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key.getValue());
        }

        private static void logKeyStatesIfChanged() {
            boolean lockHeld = isLockOperationKeyHeld();
            boolean bypassHeld = isBypassKeyHeld();
            if (lockHeld != lastLoggedLockOperationKeyState || bypassHeld != lastLoggedBypassLockKeyState) {
                DebugLogger.debug("Forge key state changed: lockOperation={} bypass={}", lockHeld, bypassHeld);
                lastLoggedLockOperationKeyState = lockHeld;
                lastLoggedBypassLockKeyState = bypassHeld;
                ForgeFavoriteNetworking.sendBypassKeyState(bypassHeld);
            }
        }
    }
}
