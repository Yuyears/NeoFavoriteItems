package mycraft.yuyears.neofavoriteitems.client;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.OverlayProfileConfig;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiCanvases;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiScreen;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiTheme;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValidationResult;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValueBinding;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiButton;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiColorPicker;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiCycleButton;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiDropdown;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiNumberField;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiSearchDropdown;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiSlider;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiTabs;
import mycraft.yuyears.neofavoriteitems.client.ui.control.NfiToggle;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiConfigPanel;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiConfigRow;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiConfigSection;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiWidgetGroup;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.legacy.Audit;
import mycraft.yuyears.neofavoriteitems.legacy.Nfi;
import mycraft.yuyears.neofavoriteitems.legacy.Policy;
import mycraft.yuyears.neofavoriteitems.render.CustomAssetRegistry;
import mycraft.yuyears.neofavoriteitems.render.CustomTextureManager;
import mycraft.yuyears.neofavoriteitems.render.OverlayColorMode;
import mycraft.yuyears.neofavoriteitems.render.OverlayLayer;
import mycraft.yuyears.neofavoriteitems.render.OverlayLayerList;
import mycraft.yuyears.neofavoriteitems.render.OverlayMaterialMode;
import mycraft.yuyears.neofavoriteitems.render.OverlayMode;
import mycraft.yuyears.neofavoriteitems.render.OverlayPlacement;
import mycraft.yuyears.neofavoriteitems.render.OverlayProfile;
import mycraft.yuyears.neofavoriteitems.render.OverlayRenderPhase;
import mycraft.yuyears.neofavoriteitems.render.OverlayTextureCatalog;
import mycraft.yuyears.neofavoriteitems.render.SlotRenderTarget;
import mycraft.yuyears.neofavoriteitems.render.pipeline.OverlayDrawEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundEventAccessor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class NeoFavoriteItemsConfigScreen extends NfiScreen {
   private static final long SOUND_PREVIEW_COOLDOWN_MS = 200L;
   private static final List<NeoFavoriteItemsConfigScreen.PreviewMode> PREVIEW_MODES = Arrays.asList(NeoFavoriteItemsConfigScreen.PreviewMode.values());
   private static final List<OverlayMaterialMode> MATERIAL_MODES = Arrays.asList(OverlayMaterialMode.values());
   private static final List<NfiUiTheme> THEMES = Arrays.asList(NfiUiTheme.values());
   private static final List<OverlayColorMode> COLOR_MODES = Arrays.asList(
      OverlayColorMode.TINT, OverlayColorMode.NATIVE, OverlayColorMode.MULTIPLY, OverlayColorMode.GRAYSCALE, OverlayColorMode.REPLACE
   );
   private static final List<OverlayProfileConfig.OpacityBehavior> OPACITY_BEHAVIORS = Arrays.asList(OverlayProfileConfig.OpacityBehavior.values());
   private static final List<OverlayPlacement.Anchor> ANCHORS = Arrays.asList(OverlayPlacement.Anchor.values());
   private static final List<NeoFavoriteItemsConfigScreen.ConfigPage> CONFIG_PAGES = COMMUNITY_FEATURES
      ? Arrays.asList(ConfigPage.values())
      : Arrays.asList(ConfigPage.RENDERING, ConfigPage.CLIENT_LOGIC, ConfigPage.SERVER_RULES);
   private static final List<NeoFavoriteItemsConfig.SlotMoveBehavior> MOVE_BEHAVIORS = Arrays.asList(NeoFavoriteItemsConfig.SlotMoveBehavior.values());
   private final OverlayDrawEngine drawEngine = new OverlayDrawEngine();
   private final GuiScreen previousScreen;
   private OverlayProfileConfig lockedProfile;
   private OverlayProfileConfig bypassProfile;
   private OverlayProfileConfig lockableProfile;
   private OverlayProfileConfig unlockableProfile;
   private NfiUiTheme theme = NfiUiTheme.DEFAULT;
   private NeoFavoriteItemsConfigScreen.PreviewMode previewMode = NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL;
   private NeoFavoriteItemsConfigScreen.PreviewMode profileTab = NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL;
   private int layerIndex;
   private long lastLayerActionNanos;
   private NeoFavoriteItemsConfigScreen.ConfigPage configPage = NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING;
   private String assetSummary = "";
   private NfiTabs<NeoFavoriteItemsConfigScreen.PreviewMode> profileTabs;
   private NfiTabs<NeoFavoriteItemsConfigScreen.ConfigPage> configTabs;
   private NfiCycleButton<NfiUiTheme> themeControl;
   private NfiCycleButton<NeoFavoriteItemsConfigScreen.PreviewMode> previewModeControl;
   private NfiButton keepDraftButton;
   private NfiToggle showVisualFeedbackControl;
   private NfiToggle playSoundFeedbackControl;
   private NfiSearchDropdown<String> feedbackSoundControl;
   private NfiSlider feedbackVolumeControl;
   private NfiSlider feedbackPitchControl;
   private boolean showVisualFeedbackDraft;
   private boolean playSoundFeedbackDraft;
   private String feedbackSoundDraft;
   private float feedbackVolumeDraft;
   private float feedbackPitchDraft;
   private long lastSoundPreviewAt = -200L;
   private ISound lastSoundPreview;
   private ServerRulesDraft serverRulesDraft;
   private final List<NfiWidget> soundDependentControls = new ArrayList<>();
   private final List<NfiWidget> serverRuleControls = new ArrayList<>();
   private long observedServerAccessRevision = -1L;
   private long lastDraftMutationNanos;
   private boolean autoSavedDraft;
   private boolean editedClient;
   private boolean editedServer;
   private ClientDraftSnapshot openedSnapshot;
   private boolean dropdownCapturedMouse;
   private NfiConfigPanel configPanel;
   private int contentLeft;
   private int contentWidth;
   private int configTop;
   private int configHeight;
   private int previewX;
   private int previewY;
   private final Map<String, Boolean> sectionExpansion = new HashMap<>();
   private final Map<NeoFavoriteItemsConfigScreen.PreviewMode, List<OverlayProfileConfig>> layerDrafts = new EnumMap<>(
      NeoFavoriteItemsConfigScreen.PreviewMode.class
   );
   private final Map<OverlayProfileConfig, NeoFavoriteItemsConfigScreen.LayerControlSet> layerControls = new IdentityHashMap<>();
   private boolean rebuildRequested;
   private boolean hudDraft = Nfi.hud();
   private boolean bogoDraft = Nfi.bogo();
   private final Policy protection = new Policy();
   private int override = -1;
   private int openedSlot = -1;
   private boolean globalEdited;
   private boolean slotEdited;
   private boolean policyEdited;
   private long appliedUntil;
   private NeoFavoriteItemsConfigScreen.ConfigPage laidOut;
   private int deathMode;
   private boolean persist;

   public NeoFavoriteItemsConfigScreen(GuiScreen var1) {
      super(I18n.func_135052_a("screen.neo_favorite_items.title", new Object[0]));
      this.previousScreen = var1;
      ServerConfigAccess.request();
      this.loadDraft();
   }

   public void func_73876_c() {
      ConfigManager.getInstance().reloadIfChanged();
      if (ConfigManager.getInstance().isDraftDirty()
         && !ConfigManager.getInstance().isExternalChangeDetected()
         && this.lastDraftMutationNanos != 0L
         && System.nanoTime() - this.lastDraftMutationNanos >= 400000000L) {
         this.applyClientDraftToConfig();
         ConfigManager.getInstance().saveClientConfig();
         ConfigManager.getInstance().setDraftDirty(false);
         this.autoSavedDraft = true;
         this.lastDraftMutationNanos = 0L;
      }

      if (this.feedbackSoundControl != null) {
         this.feedbackSoundControl.tick();
      }

      super.func_73876_c();
   }

   public static void open(Minecraft var0) {
      if (!(var0.field_71462_r instanceof NeoFavoriteItemsConfigScreen)) {
         var0.func_147108_a(new NeoFavoriteItemsConfigScreen(var0.field_71462_r));
      }
   }

   @Override
   protected void init() {
      int var1 = this.configPanel != null && this.laidOut == this.configPage ? this.configPanel.scrollOffset() : 0;
      this.laidOut = this.configPage;
      this.clearPageControlReferences();
      this.contentWidth = Math.min(420, Math.max(300, this.field_146294_l - 16));
      this.contentLeft = Math.max(8, (this.field_146294_l - this.contentWidth) / 2);
      int var2 = this.contentLeft + 10;
      int var3 = this.contentWidth - 20;
      this.configTabs = new NfiTabs<>(var2, 32, var3, 20, this.pageBinding(), CONFIG_PAGES, this::pageLabel);
      this.configTabs.setPrimaryStyle(true);
      this.configTabs.setEnabled(NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES, ServerConfigAccess.snapshot() != null);
      this.configTabs.widgets().forEach(this::addRenderableWidget);
      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING) {
         int var4 = Math.min(16, var3 / 16);
         this.profileTabs = new NfiTabs<>(var2 + var4, 57, var3 - var4 * 2, 18, this.profileBinding(), PREVIEW_MODES, this::profileLabel);
         this.profileTabs.setSegmentedStyle(true);
         this.profileTabs.widgets().forEach(this::addRenderableWidget);
         this.previewX = this.contentLeft + this.contentWidth - 108;
         this.previewY = 92;
         int var5 = Math.max(120, this.previewX - var2 - 8);
         int var6 = (var5 - 4) / 2;
         this.previewModeControl = new NfiCycleButton<>(
            var2,
            128,
            var6,
            20,
            this.previewModeBinding(),
            PREVIEW_MODES,
            var1x -> I18n.func_135052_a("screen.neo_favorite_items.preview_mode", new Object[]{this.profileLabel(var1x)})
         );
         this.themeControl = new NfiCycleButton<>(
            var2 + var6 + 4,
            128,
            var5 - var6 - 4,
            20,
            this.themeBinding(),
            THEMES,
            var0 -> I18n.func_135052_a("screen.neo_favorite_items.theme", new Object[]{var0.name()})
         );
         this.previewModeControl.widget().setTooltip("切换正在编辑和预览的标记状态。每种状态单独保存图层。");
         this.themeControl.widget().setTooltip("切换配置界面的配色。");
         this.addRenderableWidget(this.previewModeControl.widget());
         this.addRenderableWidget(this.themeControl.widget());
         this.configTop = 156;
      } else {
         this.profileTabs = null;
         this.configTop = this.showSlotHelp() ? 86 : 68;
      }

      this.configHeight = Math.max(24, this.field_146295_m - this.configTop - 42);
      int var7 = Compat.clamp(var3 / 3, 96, 128);
      this.configPanel = new NfiConfigPanel(var2, this.configTop, var3, var7, this.sectionExpansion);
      this.configPanel.setViewportHeight(this.configHeight);
      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING) {
         this.buildLayerControls();
      } else if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.CLIENT_LOGIC) {
         this.buildClientLogicControls();
      } else if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION) {
         this.protections();
      } else if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.DIAGNOSTICS) {
         this.diagnostics();
      } else {
         this.buildServerRuleControls();
      }

      this.configPanel.finalizeLayout();
      if (var1 > 0) {
         this.configPanel.restoreScroll(var1);
      }

      this.syncMaterialPopupBounds();
      this.configPanel.sectionHeaders().forEach(this::addRenderableWidget);
      int var8 = this.contentLeft + (this.contentWidth - 284) / 2;
      NfiButton var9 = new NfiButton(
         var8, this.field_146295_m - 31, 68, 20, I18n.func_135052_a("screen.neo_favorite_items.reset", new Object[0]), var1x -> this.resetActivePage()
      );
      var9.active = this.configPage != NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES || ServerConfigAccess.canEdit();
      var9.setTooltip(var9.active ? "重置当前页的设置。点击应用后保存。" : "需要服务器管理权限。");
      this.addRenderableWidget(var9);
      this.addRenderableWidget(
            new NfiButton(
               var8 + 72, this.field_146295_m - 31, 68, 20, I18n.func_135052_a("screen.neo_favorite_items.reload", new Object[0]), var1x -> this.reloadDraft()
            )
         )
         .setTooltip("重新读取已保存的设置，放弃未保存的改动。");
      this.addRenderableWidget(
            new NfiButton(
               var8 + 144, this.field_146295_m - 31, 68, 20, I18n.func_135052_a("screen.neo_favorite_items.apply", new Object[0]), var1x -> this.applyDraft()
            )
         )
         .setTooltip("保存改动并留在当前页面。之后取消只撤销本次应用后的改动。");
      this.addRenderableWidget(
            new NfiButton(
               var8 + 216, this.field_146295_m - 31, 68, 20, I18n.func_135052_a("screen.neo_favorite_items.cancel", new Object[0]), var1x -> this.onClose()
            )
         )
         .setTooltip("退出配置，放弃上次应用后的改动。");
      this.keepDraftButton = new NfiButton(
         this.contentLeft + this.contentWidth - 90,
         this.field_146295_m - 50,
         80,
         16,
         I18n.func_135052_a("screen.neo_favorite_items.keep_draft", new Object[0]),
         var1x -> this.keepDraft()
      );
      this.keepDraftButton.visible = false;
      this.addRenderableWidget(this.keepDraftButton);
      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING) {
         this.refreshAssets();
      }

      this.syncControls();
   }

   private void buildRenderingControls(OverlayProfileConfig var1) {
      this.configPanel.beginSection(I18n.func_135052_a("screen.neo_favorite_items.group.material", new Object[0]));
      int var2 = Math.max(1, this.configPanel.controlWidth() * 2 / 3);
      int var3 = Math.max(1, var2 / 2);
      NfiButton var4 = new NfiButton(
         0, 0, var2, 20, I18n.func_135052_a("screen.neo_favorite_items.refresh_assets", new Object[0]), var1x -> this.refreshAssets()
      );
      NfiButton var5 = new NfiButton(var2, 0, var3, 20, "", var1x -> {
         var4.setFocused(false);
         PlatformFavoriteSupport.openCustomAssetsDirectory();
      });
      var4.setTooltip("重新扫描自定义材质目录，更新可用素材。");
      var5.setIcon(new ResourceLocation("neo_favorite_items", "textures/folder.png"));
      var5.setTooltip(I18n.func_135052_a("screen.neo_favorite_items.open_assets_folder", new Object[0]));
      NfiWidgetGroup var6 = new NfiWidgetGroup(0, 0);
      var6.addRelative(var4, 0, 0);
      var6.addRelative(var5, var2, 0);
      NfiConfigRow var7 = new NfiConfigRow(I18n.func_135052_a("screen.neo_favorite_items.custom_assets_label", new Object[0]), var6, Arrays.asList(var4, var5));
      var7.setWidgetGap(0);
      this.configPanel.add(var7);
      this.addRenderableWidget(var4);
      this.addRenderableWidget(var5);
      NfiCycleButton var8 = new NfiCycleButton<>(
         0,
         0,
         1,
         20,
         this.materialModeBinding(var1),
         MATERIAL_MODES,
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.material_mode." + var0.name().toLowerCase(Locale.ROOT), new Object[0])
      );
      this.addHelpRow("material_mode_label", var8.widget());
      NfiDropdown<String> var9 = new NfiDropdown<>(0, 0, this.configPanel.controlWidth(), 4, this.materialBinding(var1), this.materialValues(), this::materialLabel);
      var9.setOptionRenderer((var1x, var2x, var3x, var4x, var5x, var6x, var7x) -> {
         ResourceLocation var8x = OverlayTextureCatalog.textureFor(var1.style, var2x);
         if (var8x != null) {
            var1x.blit(var8x, var3x + 3, var4x + 3, 0, 0, 14, 14, 14, 14);
         }
      });
      var9.button().setTooltip("选择当前图层使用的标记图案。");
      this.addRenderableWidget(var9.button());
      this.configPanel
         .add(new NfiConfigRow(I18n.func_135052_a("screen.neo_favorite_items.material_label", new Object[0]), var9.group(), Arrays.asList(var9.button())));
      this.configPanel.endSection();
      this.configPanel.beginSection(I18n.func_135052_a("screen.neo_favorite_items.group.color", new Object[0]));
      NfiCycleButton<OverlayColorMode> var10 = new NfiCycleButton<>(
         0,
         0,
         1,
         20,
         this.colorModeBinding(var1),
         COLOR_MODES,
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.color_mode." + var0.name().toLowerCase(Locale.ROOT), new Object[0])
      );
      var10.setTooltipFactory(var0 -> I18n.func_135052_a("screen.neo_favorite_items.color_mode.tooltip." + var0.name().toLowerCase(Locale.ROOT), new Object[0]));
      this.addHelpRow("color_mode_label", var10.widget());
      NfiColorPicker var11 = new NfiColorPicker(this.field_146289_q, 0, 0, 1, this.colorBinding(var1));
      var11.setWidth(this.configPanel.controlWidth());
      this.configPanel
         .add(new NfiConfigRow(I18n.func_135052_a("screen.neo_favorite_items.color_label", new Object[0]), var11.group(), Arrays.asList(var11.button())));
      var11.button().setTooltip("打开调色板，调整此图层的标记颜色。");
      this.addRenderableWidget(var11.button());
      NfiCycleButton var12 = null;
      if (this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL) {
         var12 = new NfiCycleButton<>(
            0,
            0,
            1,
            20,
            this.opacityBehaviorBinding(var1),
            OPACITY_BEHAVIORS,
            var0 -> I18n.func_135052_a("screen.neo_favorite_items.opacity_behavior." + var0.name().toLowerCase(Locale.ROOT), new Object[0])
         );
         this.addHelpRow("opacity_behavior_label", var12.widget());
      }

      NfiSlider var13 = new NfiSlider(
         0,
         0,
         1,
         20,
         0.0,
         1.0,
         this.opacityBinding(var1),
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.opacity", new Object[]{Math.round(var0 * 100.0)})
      );
      this.addHelpRow("opacity_label", var13);
      this.configPanel.endSection();
      this.configPanel.beginSection(I18n.func_135052_a("screen.neo_favorite_items.group.geometry", new Object[0]));
      NfiCycleButton var14 = new NfiCycleButton<>(
         0,
         0,
         1,
         20,
         this.anchorBinding(var1),
         ANCHORS,
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.anchor." + var0.name().toLowerCase(Locale.ROOT), new Object[0])
      );
      this.addHelpRow("anchor_label", var14.widget());
      NfiNumberField var15 = this.numberField(this.offsetXBinding(var1));
      NfiNumberField var16 = this.numberField(this.offsetYBinding(var1));
      NfiNumberField var17 = this.numberField(this.widthBinding(var1));
      NfiNumberField var18 = this.numberField(this.heightBinding(var1));
      NfiNumberField var19 = this.numberField(this.scaleBinding(var1));
      NfiNumberField var20 = this.numberField(this.rotationBinding(var1));
      NfiNumberField var21 = this.numberField(this.zIndexBinding(var1));
      NfiToggle var22 = new NfiToggle(0, 0, 1, 20, this.overflowBinding(var1), var0 -> I18n.func_135052_a(var0 ? "options.on" : "options.off", new Object[0]));
      NfiToggle var23 = new NfiToggle(0, 0, 1, 20, this.clipBinding(var1), var0 -> I18n.func_135052_a(var0 ? "options.on" : "options.off", new Object[0]));
      int var24 = Math.max(1, (this.configPanel.controlWidth() - 8) / 2);
      var15.widget().setWidth(var24);
      var16.widget().setWidth(var24);
      var17.widget().setWidth(var24);
      var18.widget().setWidth(var24);
      NfiWidgetGroup var25 = new NfiWidgetGroup(0, 0);
      var25.addRelative(var15.widget(), 0, 0);
      var25.addRelative(var16.widget(), var24 + 8, 0);
      this.addHelpRow("offset", var25, Arrays.asList(var15.widget(), var16.widget()));
      NfiWidgetGroup var26 = new NfiWidgetGroup(0, 0);
      var26.addRelative(var17.widget(), 0, 0);
      var26.addRelative(var18.widget(), var24 + 8, 0);
      this.addHelpRow("render_size", var26, Arrays.asList(var17.widget(), var18.widget()));
      this.addHelpRow("scale", var19.widget());
      this.addHelpRow("rotation", var20.widget());
      this.addHelpRow("z_index", var21.widget());
      this.configPanel.endSection();
      this.configPanel.beginSection(I18n.func_135052_a("screen.neo_favorite_items.group.bounds", new Object[0]));
      this.addHelpRow("overflow", var22.widget());
      this.addHelpRow("clip", var23.widget());
      this.configPanel.endSection();
      this.layerControls
         .put(
            var1,
            new NeoFavoriteItemsConfigScreen.LayerControlSet(
               var4, var8, var9, var10, var12, var14, var13, var11, var15, var16, var17, var18, var19, var20, var21, var22, var23
            )
         );
   }

   private boolean showSlotHelp() {
      return this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION && this.override < 0;
   }

   public NeoFavoriteItemsConfigScreen(int var1) {
      this((GuiScreen)null);
      this.openedSlot = this.override = var1;
      this.configPage = NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION;
   }

   private NfiButton choice(String var1, Supplier<Integer> var2, Consumer<Integer> var3, String... var4) {
      ArrayList var5 = new ArrayList();

      for (int var6 = 0; var6 < var4.length; var6++) {
         var5.add(var6);
      }

      NfiButton var7 = new NfiCycleButton<>(0, 0, 1, 20, NfiValueBinding.unchecked(var2, var3, () -> 0, () -> {}), var5, var1x -> var4[var1x]).widget();
      var7.setTooltip(ConfigHelp.setting(var1));
      this.addRow(this.configPanel, var1, var7);
      return var7;
   }

   private void switchScope(int var1) {
      this.override = var1;
      this.configPage = NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION;
      this.laidOut = null;
      this.rebuildRenderingPage();
   }

   private void protections() {
      if (this.openedSlot >= 0) {
         int var1 = this.override >= 0 ? -1 : this.openedSlot;
         NfiButton var2 = new NfiButton(0, 0, 1, 20, var1 < 0 ? "编辑全局" : "返回单槽 #" + var1, var2x -> this.switchScope(var1));
         var2.setTooltip("全局和单槽共用本次修改。切换后可预览，点击应用后保存。");
         this.addRow(this.configPanel, "设置范围", var2);
      }

      if (this.override < 0) {
         this.choice("防护强度", () -> this.protection.tier, var1x -> {
            this.protection.tier = var1x;
            this.markPolicy();
            this.rebuildRenderingPage();
         }, "兼容", "增强");
         this.choice("仅客户端批量操作", () -> this.protection.strict() ? 1 : 0, var1x -> {
            this.protection.strict(var1x == 1);
            this.markPolicy();
         }, "智能逐格转移", "严格双端保护").setTooltip("服务器未安装同版 NFI 时，仅拆分可确认安全的批量操作。严格模式拦截涉及锁定格的整区请求。");
         this.choice("临时绕过策略", () -> this.protection.bypass, var1x -> {
            this.protection.bypass = var1x;
            this.markPolicy();
         }, "普通绕过", "防误触长按", "强制死锁");
         this.choice("长按时间", () -> Arrays.asList(250, 500, 750, 1000, 1500, 2000).indexOf(this.protection.delay), var1x -> {
            this.protection.delay = new int[]{250, 500, 750, 1000, 1500, 2000}[var1x];
            this.markPolicy();
         }, "250 ms", "500 ms", "750 ms", "1 秒", "1.5 秒", "2 秒");
         this.choice("物品记忆精度", () -> this.protection.match, var1x -> {
            this.protection.match = var1x;
            this.markPolicy();
         }, "严格 · ID + 元数据 + NBT", "普通 · ID + 元数据", "宽松 · ID");
      } else {
         NfiButton var5 = new NfiButton(0, 0, 1, 20, "跟随全局", var1x -> {
            this.protection.reset(this.override);
            this.markPolicy();
            this.rebuildRenderingPage();
         });
         var5.setTooltip("清除此格的独立设置，全部改为跟随全局。点击应用后保存。");
         this.addRow(this.configPanel, "玩家槽位 #" + this.override, var5);
      }

      this.action(Policy.Action.STACK);
      this.action(Policy.Action.MEMORY);
      this.configPanel.beginSection("点击、拖动与换位");

      for (Policy.Action var4 : new Policy.Action[]{
         Policy.Action.LEFT,
         Policy.Action.RIGHT,
         Policy.Action.DOUBLE,
         Policy.Action.DRAG,
         Policy.Action.SHIFT,
         Policy.Action.SWAP,
         Policy.Action.OFF,
         Policy.Action.DROP,
         Policy.Action.THROW
      }) {
         this.action(var4);
      }

      this.configPanel.endSection();
      this.configPanel.beginSection("拾取、整理与自动化");

      for (Policy.Action var14 : new Policy.Action[]{Policy.Action.PICK, Policy.Action.SORT, Policy.Action.REFILL, Policy.Action.EXTRACT, Policy.Action.CRAFT}) {
         this.action(var14);
      }

      this.configPanel.endSection();
      this.configPanel.beginSection("主动使用与物品变化");

      for (Policy.Action var15 : new Policy.Action[]{
         Policy.Action.PLACE, Policy.Action.FOOD, Policy.Action.USE, Policy.Action.ATTACK, Policy.Action.BREAK, Policy.Action.CONVERT
      }) {
         this.action(var15);
      }

      this.configPanel.endSection();
   }

   private void markPolicy() {
      this.policyEdited = true;
      if (this.override < 0) {
         this.globalEdited = true;
      } else {
         this.slotEdited = true;
      }
   }

   private void action(Policy.Action var1) {
      String[] var2 = this.override < 0 ? new String[]{"禁止", "允许"} : new String[]{this.protection.allow(-1, var1) ? "全局-允许" : "全局-禁止", "允许", "禁止"};
      NfiButton var3 = this.choice(var1.label, () -> this.protection.mode(this.override, var1), var2x -> {
         this.protection.change(this.override, var1, var2x);
         this.markPolicy();
      }, var2);
      if (Nfi.mandatory(var1)) {
         var3.active = false;
         var3.setMessage("服务器限制 · 禁止");
      }

      String var4 = ConfigHelp.action(var1);
      if (var1 == Policy.Action.PICK
         && this.field_146297_k.field_71439_g != null
         && !this.field_146297_k.func_71387_A()
         && ServerConfigAccess.snapshot() == null) {
         var4 = var4 + "\n§e当前仅本地保护。服务器需安装同版 NFI 才能控制拾取。§r";
      }

      if (this.protection.tier == 0 && var1 == Policy.Action.EXTRACT) {
         var3.active = false;
         var3.setMessage("仅增强档生效");
         var3.setTooltip(var4 + "\n兼容档放行此操作。切换到增强档可编辑，原设置会保留。");
      } else {
         var3.setTooltip(var4 + (var3.active ? (this.override >= 0 ? "\n「全局」随全局设置变化。单独选择「允许」或「禁止」只影响此格。" : "") : "\n服务器已禁止此操作。"));
      }
   }

   private void diagnostics() {
      this.addRow(
         this.configPanel, "手提包内部锁定", this.toggle(() -> this.protection.handy, var1x -> this.protection.handy = var1x, () -> this.policyEdited = true).widget()
      );
      this.addRow(
         this.configPanel,
         "异常自动报告",
         this.toggle(() -> this.protection.autoReport(), var1x -> this.protection.autoReport(var1x), () -> this.policyEdited = true).widget()
      );
      this.addRow(
         this.configPanel, "详细拦截日志", this.toggle(() -> this.protection.trace, var1x -> this.protection.trace = var1x, () -> this.policyEdited = true).widget()
      );
      NfiButton var1 = new NfiButton(
         0, 0, 1, 20, "导出报告 · 已存 " + Audit.count() + " / 32", var0 -> var0.setMessage(Audit.export() ? "已导出 · 已存 " + Audit.count() + " / 32" : "导出失败，请检查日志")
      );
      var1.setTooltip("config/NFI/diagnostics · 仅保留最新 32 份报告");
      this.addRow(this.configPanel, "最近事件 " + Audit.recent().size() + " / 32", var1);
      NfiButton var2 = new NfiButton(0, 0, 1, 20, Nfi.status(), var0 -> {});
      var2.active = false;
      this.addRow(this.configPanel, "同步状态", var2);
      NfiButton var3 = new NfiButton(0, 0, 1, 20, Nfi.lockName() + " + 右键已锁玩家格", var0 -> {});
      var3.active = false;
      this.addRow(this.configPanel, "单槽设置", var3);
      this.configPanel.beginSection("最近拦截与异常");

      for (String var5 : Audit.recent()) {
         NfiButton var6 = new NfiButton(0, 0, 1, 20, var5.substring(10, Math.min(43, var5.length())), var0 -> {});
         var6.setTooltip(var5);
         this.addRow(this.configPanel, var5.substring(0, 8), var6);
      }

      this.configPanel.endSection();
   }

   private void buildClientLogicControls() {
      this.showVisualFeedbackControl = this.toggle(() -> this.showVisualFeedbackDraft, var1x -> this.showVisualFeedbackDraft = var1x, this::markDirty);
      this.playSoundFeedbackControl = this.toggle(() -> this.playSoundFeedbackDraft, var1x -> this.playSoundFeedbackDraft = var1x, () -> {
         this.markDirty();
         this.updateLogicDependencies();
      });
      this.addHelpRow("logic.visual_feedback", this.showVisualFeedbackControl.widget());
      this.addHelpRow("logic.sound_feedback", this.playSoundFeedbackControl.widget());
      this.addHelpRow("nfi14.hud", this.toggle(() -> this.hudDraft, var1x -> this.hudDraft = var1x, this::markDirty).widget());
      if (COMMUNITY_FEATURES) this.addHelpRow("nfi14.bogo", this.toggle(() -> this.bogoDraft, var1x -> this.bogoDraft = var1x, this::markDirty).widget());
      int var1 = this.configPanel.controlWidth();
      this.feedbackSoundControl = new NfiSearchDropdown<>(
         this.field_146289_q,
         0,
         0,
         var1,
         NfiValueBinding.unchecked(
            () -> this.feedbackSoundDraft,
            var1x -> this.feedbackSoundDraft = var1x,
            () -> (new NeoFavoriteItemsConfig()).feedback.feedbackSound,
            this::markDirty
         ),
         var0 -> var0 == null ? "" : var0,
         Function.identity(),
         this::soundIdPage,
         NfiSearchDropdown.Options.searchableLazyQuery(),
         I18n.func_135052_a("screen.neo_favorite_items.no_more", new Object[0])
      );
      this.feedbackSoundControl.setOptionAction(NfiCanvases.PLAY, this::previewSound);
      this.feedbackSoundControl.setOptionTooltipFactory(this::soundSubtitle);
      this.addHelpRow("logic.sound_id", this.feedbackSoundControl.group(), this.feedbackSoundControl.widgets());
      this.feedbackVolumeControl = new NfiSlider(
         0,
         0,
         1,
         20,
         0.0,
         1.0,
         NfiValueBinding.unchecked(() -> (double)this.feedbackVolumeDraft, var1x -> this.feedbackVolumeDraft = var1x.floatValue(), () -> 0.5, this::markDirty),
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.logic.volume_value", new Object[]{Math.round(var0 * 100.0)})
      );
      this.feedbackPitchControl = new NfiSlider(
         0,
         0,
         1,
         20,
         0.0,
         2.0,
         NfiValueBinding.unchecked(() -> (double)this.feedbackPitchDraft, var1x -> this.feedbackPitchDraft = var1x.floatValue(), () -> 1.0, this::markDirty),
         var0 -> I18n.func_135052_a("screen.neo_favorite_items.logic.pitch_value", new Object[]{String.format(Locale.ROOT, "%.2f", var0)})
      );
      this.addHelpRow("logic.volume", this.feedbackVolumeControl);
      this.addHelpRow("logic.pitch", this.feedbackPitchControl);
      this.soundDependentControls.clear();
      this.soundDependentControls.addAll(this.feedbackSoundControl.widgets());
      this.soundDependentControls.add(this.feedbackVolumeControl);
      this.soundDependentControls.add(this.feedbackPitchControl);
      this.updateLogicDependencies();
   }

   private void buildServerRuleControls() {
      if (this.serverRulesDraft != null && ServerConfigAccess.snapshot() != null) {
         this.serverRuleControls.clear();
         if (COMMUNITY_FEATURES) {
            NfiButton var1 = new NfiButton(0, 0, 1, 20, "编辑全局", var1x -> this.switchScope(-1));
            var1.setTooltip("单槽跟随这里的全局权限。数字键、副手、单个丢弃和整组丢弃分别设置。");
            this.addRow(this.configPanel, "个人锁定规则", var1);
         }
         NfiToggle var2 = this.serverToggle(
            () -> this.serverRulesDraft.autoUnlockEmptySlots, var1x -> this.serverRulesDraft.autoUnlockEmptySlots = var1x, this::updateServerDependencies
         );
         NfiToggle var3 = this.serverToggle(
            () -> this.serverRulesDraft.lockEmptySlots, var1x -> this.serverRulesDraft.lockEmptySlots = var1x, this::updateServerDependencies
         );
         NfiToggle var4 = this.serverToggle(
            () -> this.serverRulesDraft.allowItemsIntoLockedEmptySlots, var1x -> this.serverRulesDraft.allowItemsIntoLockedEmptySlots = var1x, () -> {}
         );
         this.addServerRow("auto_unlock_empty", var2.widget());
         this.addServerRow("lock_empty", var3.widget());
         this.addServerRow("allow_into_locked_empty", var4.widget());
         this.configPanel.beginSection("锁定交互限制");
         this.addServerToggle("prevent_click", () -> this.serverRulesDraft.preventClick, var1x -> this.serverRulesDraft.preventClick = var1x);
         this.addServerToggle("prevent_drop", () -> this.serverRulesDraft.preventDrop, var1x -> this.serverRulesDraft.preventDrop = var1x);
         this.addServerToggle("prevent_quick_move", () -> this.serverRulesDraft.preventQuickMove, var1x -> this.serverRulesDraft.preventQuickMove = var1x);
         this.addServerToggle("prevent_shift_click", () -> this.serverRulesDraft.preventShiftClick, var1x -> this.serverRulesDraft.preventShiftClick = var1x);
         this.addServerToggle("prevent_drag", () -> this.serverRulesDraft.preventDrag, var1x -> this.serverRulesDraft.preventDrag = var1x);
         this.addServerToggle("prevent_swap", () -> this.serverRulesDraft.preventSwap, var1x -> this.serverRulesDraft.preventSwap = var1x);
         this.configPanel.endSection();
         this.addServerToggle("allow_bypass", () -> this.serverRulesDraft.allowBypassWithKey, var1x -> this.serverRulesDraft.allowBypassWithKey = var1x);
         this.choice("收藏状态移动方式", () -> MOVE_BEHAVIORS.indexOf(this.serverRulesDraft.moveBehavior), var1x -> {
            this.serverRulesDraft.moveBehavior = MOVE_BEHAVIORS.get(var1x);
            this.editedServer = true;
         }, "跟随物品", "固定在槽位").active = ServerConfigAccess.canEdit();
         this.addServerToggle("lock_split_stacks", () -> this.serverRulesDraft.lockSplitStacks, value -> this.serverRulesDraft.lockSplitStacks = value);
         if (COMMUNITY_FEATURES) {
            this.choice("数据保存", () -> this.persist ? 0 : 1, var1x -> {
               this.persist = var1x == 0;
               this.editedServer = true;
            }, "双端持久化", "仅客户端保存").active = ServerConfigAccess.canEdit();
            this.choice("死亡保护", () -> this.deathMode, var1x -> {
               this.deathMode = var1x;
               this.editedServer = true;
            }, "遵循游戏规则", "保留锁定状态", "保留锁定物品").active = ServerConfigAccess.canEdit();
         } else {
            this.addServerToggle("preserve_on_death", () -> this.serverRulesDraft.preserveLockedSlotContents,
               value -> this.serverRulesDraft.preserveLockedSlotContents = value);
         }
         this.serverRuleControls.add(var3.widget());
         this.serverRuleControls.add(var4.widget());
         this.updateServerDependencies();
      }
   }

   private void addHelpRow(String var1, NfiWidget var2) {
      if (var2.tooltip() == null) {
         var2.setTooltip(ConfigHelp.setting(var1));
      }

      this.addRow(this.configPanel, I18n.func_135052_a(var1.startsWith("nfi14.") ? var1 : "screen.neo_favorite_items." + var1, new Object[0]), var2);
   }

   private void addHelpRow(String var1, NfiWidgetGroup var2, List<NfiWidget> var3) {
      for (NfiWidget var5 : var3) {
         if (var5.tooltip() == null) {
            var5.setTooltip(ConfigHelp.setting(var1));
         }
      }

      this.addRow(this.configPanel, I18n.func_135052_a("screen.neo_favorite_items." + var1, new Object[0]), var2, var3);
   }

   private void addRow(NfiConfigPanel var1, String var2, NfiWidget var3) {
      if (var3.tooltip() == null) {
         var3.setTooltip(ConfigHelp.setting(var2));
      }

      this.addRenderableWidget(var3);
      var1.add(new NfiConfigRow(var2, var3));
   }

   private void addRow(NfiConfigPanel var1, String var2, NfiWidgetGroup var3, List<NfiWidget> var4) {
      var4.forEach(this::addRenderableWidget);
      var1.add(new NfiConfigRow(var2, var3, var4));
   }

   private void clearPageControlReferences() {
      this.layerControls.clear();
      this.profileTabs = null;
      this.themeControl = null;
      this.previewModeControl = null;
      this.feedbackSoundControl = null;
      this.soundDependentControls.clear();
      this.serverRuleControls.clear();
   }

   private NfiValueBinding<NeoFavoriteItemsConfigScreen.ConfigPage> pageBinding() {
      return NfiValueBinding.unchecked(() -> this.configPage, var1 -> {
         if (var1 != NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES || ServerConfigAccess.snapshot() != null) {
            this.configPage = var1;
         }
      }, () -> NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING, () -> this.rebuildRenderingPage());
   }

   private String pageLabel(NeoFavoriteItemsConfigScreen.ConfigPage var1) {
      return var1 == NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION && this.override >= 0
         ? "单槽 #" + this.override
         : I18n.func_135052_a("screen.neo_favorite_items.page." + var1.name().toLowerCase(Locale.ROOT), new Object[0]);
   }

   private NfiToggle toggle(Supplier<Boolean> var1, Consumer<Boolean> var2, Runnable var3) {
      return new NfiToggle(
         0, 0, 1, 20, NfiValueBinding.unchecked(var1, var2, () -> false, var3), var0 -> I18n.func_135052_a(var0 ? "options.on" : "options.off", new Object[0])
      );
   }

   private NfiToggle serverToggle(Supplier<Boolean> var1, Consumer<Boolean> var2, Runnable var3) {
      return this.toggle(var1, var2, () -> {
         this.markDirty();
         var3.run();
      });
   }

   private void addServerToggle(String var1, Supplier<Boolean> var2, Consumer<Boolean> var3) {
      this.addServerRow(var1, this.serverToggle(var2, var3, () -> {}).widget());
   }

   private void addServerRow(String var1, NfiWidget var2) {
      var2.setTooltip(ConfigHelp.setting(var1) + (COMMUNITY_FEATURES && var1.startsWith("prevent_") ? "\n这是服务器限制。单人换位和丢弃请在「全局规则」中分别设置。" : ""));
      var2.active = ServerConfigAccess.canEdit();
      this.addRow(this.configPanel, I18n.func_135052_a("screen.neo_favorite_items.server." + var1, new Object[0]), var2);
   }

   private void updateLogicDependencies() {
      this.soundDependentControls.forEach(var1 -> var1.active = this.playSoundFeedbackDraft);
   }

   private void updateServerDependencies() {
      if (this.serverRuleControls.size() >= 2 && this.serverRulesDraft != null) {
         boolean var1 = ServerConfigAccess.canEdit() && !this.serverRulesDraft.autoUnlockEmptySlots;
         this.serverRuleControls.get(0).active = var1;
         this.serverRuleControls.get(1).active = var1 && this.serverRulesDraft.lockEmptySlots;
      }
   }

   private NfiValueBinding<NeoFavoriteItemsConfigScreen.PreviewMode> profileBinding() {
      return NfiValueBinding.unchecked(() -> this.profileTab, var1 -> {
         this.profileTab = var1;
         this.layerIndex = 0;
      }, () -> NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL, this::rebuildRenderingPage);
   }

   private NfiValueBinding<OverlayMaterialMode> materialModeBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(
         () -> var1.materialMode,
         var1x -> {
            var1.materialMode = var1x;
            if (var1x == OverlayMaterialMode.MATERIAL
               && (
                  "builtin:none".equals(var1.materialId)
                     || OverlayTextureCatalog.presetStyle(var1.materialId) == NeoFavoriteItemsConfig.OverlayStyle.COLOR_OVERLAY
               )) {
               var1.materialId = OverlayTextureCatalog.presetId(NeoFavoriteItemsConfig.OverlayStyle.MARK);
               var1.style = NeoFavoriteItemsConfig.OverlayStyle.MARK;
            }
         },
         () -> OverlayMaterialMode.MATERIAL,
         () -> {
            this.markDirty();
            this.syncMaterialControlAvailability();
         }
      );
   }

   private NfiValueBinding<String> materialBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> var1.materialId, var1x -> {
         var1.materialId = var1x;
         NeoFavoriteItemsConfig.OverlayStyle var2 = OverlayTextureCatalog.presetStyle(var1x);
         if (var2 != null) {
            var1.style = var2;
         }
      }, () -> var1.materialId, this::markDirty);
   }

   private List<String> materialValues() {
      ArrayList var1 = new ArrayList<>(OverlayTextureCatalog.presetIds());
      CustomAssetRegistry var2 = PlatformFavoriteSupport.getCustomAssetRegistry();
      if (var2 != null) {
         var2.entries().forEach(var1x -> var1.add(var1x.id()));
      }

      return var1;
   }

   private String materialLabel(String var1) {
      NeoFavoriteItemsConfig.OverlayStyle var2 = OverlayTextureCatalog.presetStyle(var1);
      if ("builtin:none".equals(var1)) {
         return I18n.func_135052_a("screen.neo_favorite_items.material_mode.no_material", new Object[0]);
      } else if (var2 != null) {
         return "*" + var2.name() + "*";
      } else if (var1 != null && var1.startsWith("preset:")) {
         return "*" + var1.substring("preset:".length()).toUpperCase(Locale.ROOT) + "*";
      } else {
         return var1 == null ? "" : var1.replace("custom:", "");
      }
   }

   private NfiValueBinding<OverlayProfileConfig.OpacityBehavior> opacityBehaviorBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(
         () -> var1.opacityBehavior, var1x -> var1.opacityBehavior = var1x, () -> OverlayProfileConfig.OpacityBehavior.FIXED, this::markDirty
      );
   }

   private NfiValueBinding<OverlayPlacement.Anchor> anchorBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> var1.anchor, var1x -> var1.anchor = var1x, () -> OverlayPlacement.Anchor.SLOT_TOP_LEFT, this::markDirty);
   }

   private NfiNumberField<Float> numberField(NfiValueBinding<Float> var1) {
      return new NfiNumberField<>(this.field_146289_q, 0, 0, 1, 20, "", var1, Float::parseFloat, var0 -> var0.toString());
   }

   private NfiValueBinding<Float> floatBinding(Supplier<Float> var1, Consumer<Float> var2, float var3, float var4) {
      return new NfiValueBinding<>(
         var1,
         var2,
         () -> var3,
         var1x -> var1x != null && Float.isFinite(var1x) && var1x >= var4
            ? NfiValidationResult.ok()
            : NfiValidationResult.error(I18n.func_135052_a("screen.neo_favorite_items.invalid_number", new Object[0])),
         this::markDirty
      );
   }

   private NfiValueBinding<Float> offsetXBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.offsetX, var1x -> var1.offsetX = var1x, 0.0F, -1024.0F);
   }

   private NfiValueBinding<Float> offsetYBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.offsetY, var1x -> var1.offsetY = var1x, 0.0F, -1024.0F);
   }

   private NfiValueBinding<Float> widthBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.width, var1x -> var1.width = var1x, 16.0F, 0.01F);
   }

   private NfiValueBinding<Float> heightBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.height, var1x -> var1.height = var1x, 16.0F, 0.01F);
   }

   private NfiValueBinding<Float> scaleBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.scale, var1x -> var1.scale = var1x, 1.0F, 0.01F);
   }

   private NfiValueBinding<Float> rotationBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> var1.rotationDegrees, var1x -> var1.rotationDegrees = var1x, 0.0F, -360.0F);
   }

   private NfiValueBinding<Float> zIndexBinding(OverlayProfileConfig var1) {
      return this.floatBinding(() -> (float)var1.zIndex, var2 -> var1.zIndex = this.normalizeZ(var2), 2.0F, 0.0F);
   }

   private int normalizeZ(float var1) {
      int var2 = (int)Compat.clamp(var1, 0.0F, 1000.0F);
      return var2 == 1 ? 2 : var2;
   }

   private NfiValueBinding<Boolean> overflowBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> var1.allowOverflow, var1x -> var1.allowOverflow = var1x, () -> false, this::markDirty);
   }

   private NfiValueBinding<Boolean> clipBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> var1.clipToSlot, var1x -> var1.clipToSlot = var1x, () -> false, this::markDirty);
   }

   private void resetActivePage() {
      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING) {
         OverlayProfileConfig var1 = this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL
            ? OverlayProfileConfig.defaultLocked()
            : (
               this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
                  ? OverlayProfileConfig.defaultBypass()
                  : (
                     this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.ALT
                        ? OverlayProfileConfig.defaultLockable()
                        : OverlayProfileConfig.defaultUnlockable()
                  )
            );
         this.activeProfile().copyFrom(var1);
         this.syncDraftLegacyProfiles();
         this.syncControls();
      } else if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.CLIENT_LOGIC) {
         NeoFavoriteItemsConfig.Feedback var2 = (new NeoFavoriteItemsConfig()).feedback;
         this.showVisualFeedbackDraft = var2.showVisualFeedback;
         this.playSoundFeedbackDraft = var2.playSoundFeedback;
         this.hudDraft = true;
         this.bogoDraft = false;
         this.feedbackSoundDraft = var2.feedbackSound;
         this.feedbackVolumeDraft = var2.feedbackVolume;
         this.feedbackPitchDraft = var2.feedbackPitch;
         this.rebuildRenderingPage();
      } else {
         if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.PROTECTION) {
            this.protection.reset(this.override);
            this.markPolicy();
            this.rebuildRenderingPage();
            return;
         }

         if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.DIAGNOSTICS) {
            this.protection.handy = true;
            this.protection.trace = false;
            this.protection.autoReport(true);
            this.policyEdited = true;
            this.rebuildRenderingPage();
            return;
         }

         if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES) {
            if (!ServerConfigAccess.canEdit() || this.serverRulesDraft == null) {
               return;
            }

            this.deathMode = 0;
            this.persist = true;
            this.serverRulesDraft = ServerRulesDraft.from(ServerRulesSnapshot.from(new NeoFavoriteItemsConfig()));
            this.rebuildRenderingPage();
         }
      }

      this.markDirty();
   }

   private NfiValueBinding<NfiUiTheme> themeBinding() {
      return NfiValueBinding.unchecked(() -> this.theme, var1 -> this.theme = var1, () -> NfiUiTheme.DEFAULT, this::markDirty);
   }

   private NfiValueBinding<OverlayColorMode> colorModeBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> var1.colorMode, var1x -> var1.colorMode = var1x, () -> OverlayColorMode.MULTIPLY, this::markDirty);
   }

   private NfiValueBinding<NeoFavoriteItemsConfigScreen.PreviewMode> previewModeBinding() {
      return NfiValueBinding.unchecked(() -> this.previewMode, var1 -> this.previewMode = var1, () -> NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL, () -> {});
   }

   private NfiValueBinding<Double> opacityBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(() -> (double)var1.opacity, var1x -> var1.opacity = (float)Compat.clamp(var1x, 0.0, 1.0), () -> 0.7, this::markDirty);
   }

   private NfiValueBinding<Integer> colorBinding(OverlayProfileConfig var1) {
      return NfiValueBinding.unchecked(
         () -> var1.color, var1x -> var1.color = var1x, () -> (new NeoFavoriteItemsConfig()).overlay.locked.color, this::markDirty
      );
   }

   private void markDirty() {
      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES) {
         this.editedServer = true;
      } else {
         this.editedClient = true;
         this.applyClientDraftToConfig();
         ConfigManager.getInstance().markRuntimeConfigChanged();
         ConfigManager.getInstance().setDraftDirty(true);
         this.lastDraftMutationNanos = System.nanoTime();
      }
   }

   private void buildLayerControls() {
      List var1 = this.activeLayers();
      NfiConfigSection var2 = this.configPanel
         .beginSection(
            I18n.func_135052_a("screen.neo_favorite_items.layer_label", new Object[0]), "layer-list." + this.profileTab.name().toLowerCase(Locale.ROOT)
         );
      var2.setExpandedSilently(true);

      for (int var3 = 0; var3 < var1.size(); var3++) {
         int var4 = var3;
         String var5 = "layer." + this.profileTab.name().toLowerCase(Locale.ROOT) + "." + var3;
         NfiConfigSection var6 = this.configPanel.beginSection(I18n.func_135052_a("screen.neo_favorite_items.layer.name", new Object[]{var3 + 1}), var5);
         if (var3 > 0) {
            NfiButton var7 = new NfiButton(0, 0, 20, 20, "x", var2x -> this.removeLayer(var4));
            var7.setTooltip("移除此图层，其他图层保留。");
            var7.setPlain(true);
            var6.setTrailingWidget(var7);
         }

         var6.setToggleListener(() -> {
            if (this.layerIndex != var4) {
               this.closeTransientPopups();
               this.layerIndex = var4;
               this.syncControls();
            }
         });
         this.buildRenderingControls((OverlayProfileConfig)var1.get(var3));
         this.configPanel.endSection();
      }

      if (var1.size() < 4) {
         NfiButton var8 = new NfiButton(
            0, 0, this.configPanel.controlWidth(), 20, I18n.func_135052_a("screen.neo_favorite_items.add_layer", new Object[0]), var1x -> this.addLayer()
         );
         var8.setTooltip("为当前标记状态添加一层图案。");
         this.addRenderableWidget(var8);
         this.configPanel.addLeftWidget(var8);
      }

      this.configPanel.endSection();
   }

   private List<OverlayProfileConfig> activeLayers() {
      return this.layerDrafts
         .computeIfAbsent(
            this.profileTab,
            var1 -> new ArrayList<>(
               this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL
                  ? OverlayLayerList.normalize(ConfigManager.getInstance().getConfig().overlay.lockedLayers, OverlayProfileConfig::defaultLocked)
                  : (
                     this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
                        ? OverlayLayerList.normalize(ConfigManager.getInstance().getConfig().overlay.bypassLayers, OverlayProfileConfig::defaultBypass)
                        : (
                           this.profileTab == NeoFavoriteItemsConfigScreen.PreviewMode.ALT
                              ? OverlayLayerList.normalize(
                                 ConfigManager.getInstance().getConfig().overlay.lockableLayers, OverlayProfileConfig::defaultLockable
                              )
                              : OverlayLayerList.normalize(
                                 ConfigManager.getInstance().getConfig().overlay.unlockableLayers, OverlayProfileConfig::defaultUnlockable
                              )
                        )
                  )
            )
         );
   }

   private void addLayer() {
      if (this.layerActionReady()) {
         List var1 = this.activeLayers();
         if (var1.size() < 4) {
            var1.add(defaultLayerFor(this.profileTab));
            this.markDirty();
            this.lastLayerActionNanos = System.nanoTime();
            this.rebuildRenderingPage();
         }
      }
   }

   private void removeLayer(int var1) {
      if (this.layerActionReady()) {
         List var2 = this.activeLayers();
         if (var1 > 0 && var1 < var2.size()) {
            var2.remove(var1);
            this.closeTransientPopups();
            String var3 = "layer." + this.profileTab.name().toLowerCase(Locale.ROOT) + "." + var1;
            this.sectionExpansion.keySet().removeIf(var1x -> var1x.equals(var3) || var1x.startsWith(var3 + "."));
            this.layerIndex = Math.min(this.layerIndex, var2.size() - 1);
            this.markDirty();
            this.lastLayerActionNanos = System.nanoTime();
            this.rebuildRenderingPage();
         }
      }
   }

   private boolean layerActionReady() {
      return System.nanoTime() - this.lastLayerActionNanos >= 200000000L;
   }

   private void closeTransientPopups() {
      this.layerControls.values().stream().map(NeoFavoriteItemsConfigScreen.LayerControlSet::material).filter(Objects::nonNull).forEach(NfiDropdown::close);
      if (this.feedbackSoundControl != null) {
         this.feedbackSoundControl.close();
      }

      this.layerControls.values().forEach(var0 -> var0.colorPicker().close());
      this.setFocused(null);
      this.dropdownCapturedMouse = false;
   }

   private static OverlayProfileConfig defaultLayerFor(NeoFavoriteItemsConfigScreen.PreviewMode var0) {
      return var0 == NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL
         ? OverlayProfileConfig.defaultLocked()
         : (
            var0 == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
               ? OverlayProfileConfig.defaultBypass()
               : (var0 == NeoFavoriteItemsConfigScreen.PreviewMode.ALT ? OverlayProfileConfig.defaultLockable() : OverlayProfileConfig.defaultUnlockable())
         );
   }

   private void rebuildRenderingPage() {
      this.rebuildRequested = true;
   }

   private void rebuildWidgetsNow() {
      this.rebuildRequested = false;
      if (this.configPanel != null) {
         this.configPanel.hideAllSectionWidgets();
      }

      this.clearWidgets();
      this.init();
   }

   private void loadDraft() {
      this.protection.from(Policy.client);
      this.policyEdited = this.globalEdited = this.slotEdited = false;
      this.deathMode = Nfi.death();
      this.persist = Nfi.persist();
      this.hudDraft = Nfi.hud();
      this.bogoDraft = Nfi.bogo();
      this.sectionExpansion.clear();
      NeoFavoriteItemsConfig var1 = ConfigManager.getInstance().getConfig();

      try {
         this.theme = NfiUiTheme.valueOf(var1.feedback.uiTheme);
      } catch (IllegalArgumentException var3) {
         this.theme = NfiUiTheme.DEFAULT;
      }

      NeoFavoriteItemsConfig.Overlay var2 = var1.overlay;
      this.lockedProfile = var2.locked.copy();
      this.bypassProfile = var2.bypass.copy();
      this.lockableProfile = var2.lockable.copy();
      this.unlockableProfile = var2.unlockable.copy();
      this.layerDrafts.clear();
      this.layerDrafts.put(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL, new ArrayList<>(var2.layers(OverlayMode.LOCKED)));
      this.layerDrafts.put(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL, new ArrayList<>(var2.layers(OverlayMode.BYPASS_LOCKED)));
      this.layerDrafts.put(NeoFavoriteItemsConfigScreen.PreviewMode.ALT, new ArrayList<>(var2.layers(OverlayMode.LOCKABLE)));
      this.layerDrafts.put(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE, new ArrayList<>(var2.layers(OverlayMode.UNLOCKABLE)));
      this.showVisualFeedbackDraft = var1.feedback.showVisualFeedback;
      this.playSoundFeedbackDraft = var1.feedback.playSoundFeedback;
      this.feedbackSoundDraft = var1.feedback.feedbackSound;
      this.feedbackVolumeDraft = var1.feedback.feedbackVolume;
      this.feedbackPitchDraft = var1.feedback.feedbackPitch;
      if (ServerConfigAccess.snapshot() != null) {
         this.serverRulesDraft = ServerRulesDraft.from(ServerConfigAccess.snapshot());
      }

      ConfigManager.getInstance().setDraftDirty(false);
      if (this.openedSnapshot == null) {
         this.openedSnapshot = ClientDraftSnapshot.capture(var1);
      }
   }

   private void reloadDraft() {
      ConfigManager.getInstance().reload();
      ServerConfigAccess.request();
      this.openedSnapshot = null;
      this.autoSavedDraft = this.editedClient = this.editedServer = false;
      this.loadDraft();
      this.rebuildRenderingPage();
   }

   private void applyDraft() {
      if (this.policyEdited) {
         Nfi.commitRules(this.protection, this.slotEdited ? this.openedSlot : -1, this.globalEdited);
      }

      this.applyClientDraftToConfig();
      ConfigManager.getInstance().saveClientConfig();
      if (this.editedServer && this.serverRulesDraft != null && ServerConfigAccess.canEdit()) {
         if (COMMUNITY_FEATURES) Nfi.serverDraft(this.persist, this.deathMode);
         ServerConfigAccess.submit(this.serverRulesDraft.toSnapshot());
      }

      Nfi.preferences(this.hudDraft, COMMUNITY_FEATURES && this.bogoDraft);
      this.autoSavedDraft = this.editedClient = this.editedServer = false;
      ConfigManager.getInstance().setDraftDirty(false);
      this.policyEdited = this.globalEdited = this.slotEdited = false;
      this.protection.from(Policy.client);
      this.openedSnapshot = ClientDraftSnapshot.capture(ConfigManager.getInstance().getConfig());
      this.lastDraftMutationNanos = 0L;
      this.appliedUntil = Minecraft.func_71386_F() + 1600L;
   }

   private void keepDraft() {
      ConfigManager.getInstance().keepDraftAfterExternalChange();
      this.lastDraftMutationNanos = System.nanoTime() - 400000000L;
   }

   private void applyClientDraftToConfig() {
      NeoFavoriteItemsConfig var1 = ConfigManager.getInstance().getConfig();
      NeoFavoriteItemsConfig.Overlay var2 = var1.overlay;
      this.syncDraftLegacyProfiles();
      var2.locked.copyFrom(this.lockedProfile);
      var2.bypass.copyFrom(this.bypassProfile);
      var2.lockable.copyFrom(this.lockableProfile);
      var2.unlockable.copyFrom(this.unlockableProfile);
      var2.lockedLayers = Compat.copy(this.layerDrafts.getOrDefault(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL, Arrays.asList(this.lockedProfile.copy())));
      var2.bypassLayers = Compat.copy(this.layerDrafts.getOrDefault(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL, Arrays.asList(this.bypassProfile.copy())));
      var2.lockableLayers = Compat.copy(this.layerDrafts.getOrDefault(NeoFavoriteItemsConfigScreen.PreviewMode.ALT, Arrays.asList(this.lockableProfile.copy())));
      var2.unlockableLayers = Compat.copy(
         this.layerDrafts.getOrDefault(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE, Arrays.asList(this.unlockableProfile.copy()))
      );
      var1.feedback.showVisualFeedback = this.showVisualFeedbackDraft;
      var1.feedback.playSoundFeedback = this.playSoundFeedbackDraft;
      var1.feedback.feedbackSound = this.feedbackSoundDraft;
      var1.feedback.feedbackVolume = Compat.clamp(this.feedbackVolumeDraft, 0.0F, 1.0F);
      var1.feedback.feedbackPitch = Compat.clamp(this.feedbackPitchDraft, 0.0F, 2.0F);
      var1.feedback.uiTheme = this.theme.name();
   }

   private void syncDraftLegacyProfiles() {
      if (this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL) != null
         && !this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL).isEmpty()) {
         this.lockedProfile.copyFrom(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL).get(0));
      }

      if (this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL) != null
         && !this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL).isEmpty()) {
         this.bypassProfile.copyFrom(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL).get(0));
      }

      if (this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.ALT) != null
         && !this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.ALT).isEmpty()) {
         this.lockableProfile.copyFrom(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.ALT).get(0));
      }

      if (this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE) != null
         && !this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE).isEmpty()) {
         this.unlockableProfile.copyFrom(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE).get(0));
      }
   }

   @Override
   public void onClose() {
      this.stopSoundPreview();
      if (this.editedClient && this.openedSnapshot != null) {
         ConfigManager var1 = ConfigManager.getInstance();
         if (var1.isExternalChangeDetected()) {
            var1.reload();
         } else {
            this.openedSnapshot.restore(var1.getConfig());
            if (this.autoSavedDraft) {
               var1.saveClientConfig();
            } else {
               var1.markRuntimeConfigChanged();
            }
         }
      }

      ConfigManager.getInstance().setDraftDirty(false);
      this.field_146297_k.func_147108_a(this.previousScreen);
   }

   @Override
   public boolean mouseClicked(double var1, double var3, int var5) {
      NfiColorPicker var6 = this.openPicker();
      if (var6 != null) {
         boolean var11 = var6.mouseClicked(var1, var3, var5);
         this.setFocused(var6.activePopupWidget());
         if (!var11) {
            this.setFocused(null);
         }

         return var11;
      } else if (this.feedbackSoundControl != null && this.feedbackSoundControl.isOpen()) {
         this.dropdownCapturedMouse = true;
         this.handleFeedbackSoundClick(var1, var3, var5);
         return true;
      } else {
         NfiDropdown var7 = this.layerControls
            .values()
            .stream()
            .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
            .filter(Objects::nonNull)
            .filter(NfiDropdown::isOpen)
            .findFirst()
            .orElse(null);
         if (var7 != null) {
            this.dropdownCapturedMouse = true;
            var7.mouseClicked(var1, var3, var5);
            this.setFocused(var7.button());
            return true;
         } else {
            for (NeoFavoriteItemsConfigScreen.LayerControlSet var9 : this.layerControls.values()) {
               NfiDropdown var10 = var9.material();
               if (var10 != null && var10.button().visible && var10.button().active && var10.button().isMouseOver(var1, var3)) {
                  var10.mouseClicked(var1, var3, var5);
                  if (!var10.isOpen()) {
                     var10.open();
                  }

                  var10.layoutPopup(this.field_146295_m);
                  this.dropdownCapturedMouse = var10.isOpen();
                  if (this.feedbackSoundControl != null) {
                     this.feedbackSoundControl.close();
                  }

                  this.setFocused(var10.button());
                  return true;
               }
            }

            if (this.feedbackSoundControl != null
               && this.feedbackSoundControl.trigger().visible
               && this.feedbackSoundControl.trigger().active
               && this.feedbackSoundControl.mouseClicked(var1, var3, var5)) {
               this.dropdownCapturedMouse = this.feedbackSoundControl.isOpen();
               this.layerControls.values().forEach(var0 -> var0.material().close());
               this.focusFeedbackSoundControl();
               return true;
            } else if (this.configPanel != null && this.configPanel.mouseClicked(var1, var3, var5)) {
               this.setFocused(null);
               return true;
            } else {
               boolean var12 = super.mouseClicked(var1, var3, var5);
               if (!var12) {
                  this.setFocused(null);
               }

               return var12;
            }
         }
      }
   }

   private void handleFeedbackSoundClick(double var1, double var3, int var5) {
      this.feedbackSoundControl.mouseClicked(var1, var3, var5);
      this.focusFeedbackSoundControl();
   }

   private void focusFeedbackSoundControl() {
      this.setFocused(
         (NfiWidget)(this.feedbackSoundControl.searchBox().isFocused() ? this.feedbackSoundControl.searchBox() : this.feedbackSoundControl.trigger())
      );
   }

   @Override
   public boolean mouseReleased(double var1, double var3, int var5) {
      NfiColorPicker var6 = this.openPicker();
      if (var6 != null) {
         return var6.mouseReleased(var1, var3, var5);
      } else if (this.dropdownCapturedMouse) {
         this.dropdownCapturedMouse = false;
         return true;
      } else {
         return super.mouseReleased(var1, var3, var5);
      }
   }

   @Override
   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      NfiColorPicker var10 = this.openPicker();
      if (var10 != null) {
         return var10.mouseDragged(var1, var3, var5, var6, var8);
      } else {
         return this.dropdownCapturedMouse ? true : super.mouseDragged(var1, var3, var5, var6, var8);
      }
   }

   @Override
   public boolean keyPressed(int var1, char var2) {
      NfiColorPicker var3 = this.openPicker();
      if (var1 == 1 && var3 != null) {
         var3.close();
         return true;
      } else if (this.layerControls
         .values()
         .stream()
         .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
         .filter(Objects::nonNull)
         .anyMatch(var1x -> var1x.keyPressed(var1))) {
         return true;
      } else {
         return this.feedbackSoundControl != null && this.feedbackSoundControl.keyPressed(var1) ? true : super.keyPressed(var1, var2);
      }
   }

   @Override
   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.feedbackSoundControl != null && this.feedbackSoundControl.isOpen()) {
         this.feedbackSoundControl.mouseScrolled(var1, var3, var7);
         return true;
      } else if (this.layerControls.values().stream().map(NeoFavoriteItemsConfigScreen.LayerControlSet::material).filter(Objects::nonNull).anyMatch(var6 -> {
         if (!var6.isOpen()) {
            return false;
         } else {
            var6.mouseScrolled(var1, var3, var7);
            return true;
         }
      })) {
         return true;
      } else if (this.layerControls
         .values()
         .stream()
         .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
         .filter(Objects::nonNull)
         .anyMatch(var6 -> var6.mouseScrolled(var1, var3, var7))) {
         return true;
      } else if (this.feedbackSoundControl != null && this.feedbackSoundControl.mouseScrolled(var1, var3, var7)) {
         return true;
      } else if (this.configPanel != null && this.configPanel.mouseScrolled(var1, var3, var7)) {
         this.layerControls.values().stream().map(NeoFavoriteItemsConfigScreen.LayerControlSet::material).filter(Objects::nonNull).forEach(var1x -> {
            var1x.close();
            var1x.layoutPopup(this.field_146295_m);
         });
         this.layerControls.values().forEach(var0 -> var0.colorPicker().close());
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   private void refreshAssets() {
      CustomAssetRegistry var1 = PlatformFavoriteSupport.getCustomAssetRegistry();
      if (var1 == null) {
         this.assetSummary = I18n.func_135052_a("screen.neo_favorite_items.assets_unavailable", new Object[0]);
      } else {
         CustomTextureManager.RefreshResult var2 = PlatformFavoriteSupport.refreshCustomTextures();
         this.drawEngine.clearTextureCache();
         List var3 = var2 == null ? var1.refresh() : var2.entries();
         this.assetSummary = var3.isEmpty()
            ? I18n.func_135052_a("screen.neo_favorite_items.assets_none", new Object[0])
            : I18n.func_135052_a("screen.neo_favorite_items.assets_count", new Object[]{var3.size()});
         String var4 = I18n.func_135052_a("screen.neo_favorite_items.refresh_assets_count", new Object[]{var3.size()});
         this.layerControls.values().forEach(var1x -> var1x.refresh().setMessage(var4));
         this.layerControls.values().stream().map(NeoFavoriteItemsConfigScreen.LayerControlSet::material).filter(Objects::nonNull).forEach(var1x -> {
            var1x.setValues(this.materialValues());
            var1x.layoutPopup(this.field_146295_m);
         });
         this.syncMaterialControlAvailability();
      }
   }

   private void syncMaterialPopupBounds() {
      this.layerControls
         .values()
         .stream()
         .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
         .filter(Objects::nonNull)
         .forEach(NfiDropdown::syncPopupToButton);
   }

   private void syncControls() {
      if (this.configTabs != null) {
         this.configTabs.syncFromBinding();
      }

      if (this.profileTabs != null) {
         this.profileTabs.syncFromBinding();
         NeoFavoriteItemsConfigScreen.LayerControlSet var1 = this.layerControls.get(this.activeProfile());
         if (var1 != null) {
            var1.style().syncFromBinding();
            if (var1.material() != null) {
               var1.material().syncFromBinding();
            }

            this.syncMaterialControlAvailability();
            var1.colorMode().syncFromBinding();
            if (var1.opacityBehavior() != null) {
               var1.opacityBehavior().syncFromBinding();
            }

            if (var1.anchor() != null) {
               var1.anchor().syncFromBinding();
            }

            this.themeControl.syncFromBinding();
            this.previewModeControl.syncFromBinding();
            var1.opacity().syncFromBinding();
            var1.colorPicker().syncFromBinding();
            var1.offsetX().syncFromBinding();
            var1.offsetY().syncFromBinding();
            var1.width().syncFromBinding();
            var1.height().syncFromBinding();
            var1.scale().syncFromBinding();
            var1.rotation().syncFromBinding();
            var1.zIndex().syncFromBinding();
            var1.overflow().syncFromBinding();
            var1.clip().syncFromBinding();
         }
      }
   }

   private void syncMaterialControlAvailability() {
      this.layerControls.forEach((var0, var1) -> {
         boolean var2 = var0.materialMode == OverlayMaterialMode.MATERIAL;
         var1.material().button().active = var2;
         if (!var2) {
            var1.material().close();
         }
      });
   }

   private NfiColorPicker openPicker() {
      for (NeoFavoriteItemsConfigScreen.LayerControlSet var2 : this.layerControls.values()) {
         if (var2.colorPicker().isOpen()) {
            return var2.colorPicker();
         }
      }

      return null;
   }

   private String profileLabel(NeoFavoriteItemsConfigScreen.PreviewMode var1) {
      return var1 == NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL
         ? I18n.func_135052_a("screen.neo_favorite_items.tab.normal", new Object[0])
         : (
            var1 == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
               ? I18n.func_135052_a("screen.neo_favorite_items.tab.ctrl", new Object[0])
               : (
                  var1 == NeoFavoriteItemsConfigScreen.PreviewMode.ALT
                     ? I18n.func_135052_a("screen.neo_favorite_items.tab.alt_lock", new Object[0])
                     : I18n.func_135052_a("screen.neo_favorite_items.tab.alt_unlock", new Object[0])
               )
         );
   }

   private OverlayProfileConfig activeProfile() {
      List var1 = this.activeLayers();
      return (OverlayProfileConfig)var1.get(Compat.clamp(this.layerIndex, 0, var1.size() - 1));
   }

   @Override
   public void render(NfiGraphics var1, int var2, int var3, float var4) {
      NfiColorPicker var5 = this.openPicker();
      NfiUiRenderer.setTheme(this.theme);
      boolean var6 = this.rebuildRequested;
      if (this.observedServerAccessRevision != ServerConfigAccess.revision()) {
         this.observedServerAccessRevision = ServerConfigAccess.revision();
         if (!this.editedServer && ServerConfigAccess.snapshot() != null) {
            this.deathMode = Nfi.death();
            this.persist = Nfi.persist();
            this.serverRulesDraft = ServerRulesDraft.from(ServerConfigAccess.snapshot());
         }

         if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.SERVER_RULES && ServerConfigAccess.snapshot() == null) {
            this.configPage = NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING;
         }

         var6 = true;
      }

      NeoFavoriteItemsConfig var7 = ConfigManager.getInstance().getConfig();
      if (!ConfigManager.getInstance().isDraftDirty() && this.draftDiffersFrom(var7)) {
         this.openedSnapshot = null;
         this.editedClient = this.autoSavedDraft = false;
         this.loadDraft();
         var6 = true;
      }

      if (var6) {
         this.rebuildWidgetsNow();
      }

      this.syncMaterialPopupBounds();
      var1.fill(0, 0, this.field_146294_l, this.field_146295_m, 806359056);
      NfiUiRenderer.panel(var1, this.contentLeft, 8, this.contentWidth, this.field_146295_m - 16, this.theme.background);
      NfiUiRenderer.centeredText(var1, this.field_146289_q, this.title, this.field_146294_l / 2, 17, this.theme.text);
      int var8 = this.theme == NfiUiTheme.DARK ? this.theme.accent : this.theme.text;
      if (this.policyEdited || this.editedClient || this.editedServer) {
         this.appliedUntil = 0L;
      }

      if (Minecraft.func_71386_F() < this.appliedUntil) {
         NfiUiRenderer.text(var1, this.field_146289_q, "已应用", this.contentLeft + this.contentWidth - 49, 17, var8);
      }

      if (this.showSlotHelp()) {
         String var9 = Nfi.lockName();
         String var10 = "单槽设置  鼠标不拿物品，按住 " + var9 + " 右键已锁定的玩家槽位";
         if ("未绑定".equals(var9)) {
            var10 = "单槽设置  请先在控制中绑定收藏键，再按住它右键已锁玩家格";
         }

         if (this.field_146289_q.func_78256_a(var10) > this.contentWidth - 24) {
            var10 = "单槽设置  " + var9 + " + 右键已锁玩家格（空光标）";
         }

         NfiUiRenderer.text(var1, this.field_146289_q, var10, this.contentLeft + 12, 66, var8);
      }

      if (this.configPage == NeoFavoriteItemsConfigScreen.ConfigPage.RENDERING) {
         NfiUiRenderer.divider(var1, this.contentLeft + 10, 81, this.contentWidth - 20);
         NfiUiRenderer.text(
            var1, this.field_146289_q, I18n.func_135052_a("screen.neo_favorite_items.preview", new Object[0]), this.contentLeft + 12, 96, this.theme.accent
         );
         NfiUiRenderer.text(
            var1,
            this.field_146289_q,
            I18n.func_135052_a("screen.neo_favorite_items.assets", new Object[]{this.assetSummary}),
            this.contentLeft + 12,
            112,
            this.theme.text
         );
         this.renderPreview(var1, this.previewX, this.previewY);
      } else {
         NfiUiRenderer.divider(var1, this.contentLeft + 10, 57, this.contentWidth - 20);
      }

      if (ConfigManager.getInstance().isExternalChangeDetected()) {
         NfiUiRenderer.text(
            var1,
            this.field_146289_q,
            I18n.func_135052_a("screen.neo_favorite_items.external_change", new Object[0]),
            this.contentLeft + 12,
            this.field_146295_m - 44,
            -14249
         );
      }

      if (this.keepDraftButton != null) {
         this.keepDraftButton.visible = ConfigManager.getInstance().isExternalChangeDetected();
      }

      NfiUiRenderer.divider(var1, this.contentLeft + 10, this.configTop - 5, this.contentWidth - 20);
      this.configPanel.renderLabels(var1, this.field_146289_q, this.theme.text);
      NfiUiRenderer.divider(var1, this.contentLeft + 10, this.configTop + this.configHeight + 3, this.contentWidth - 20);
      boolean var12 = var5 != null
         || this.layerControls
            .values()
            .stream()
            .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
            .filter(Objects::nonNull)
            .anyMatch(NfiDropdown::isOpen)
         || this.feedbackSoundControl != null && this.feedbackSoundControl.isOpen();
      if (!var12) {
         this.configPanel.hoverLabel(var1, var2, var3);
      }

      super.render(var1, var12 ? Integer.MIN_VALUE : var2, var12 ? Integer.MIN_VALUE : var3, var4);
      this.layerControls
         .values()
         .stream()
         .map(NeoFavoriteItemsConfigScreen.LayerControlSet::material)
         .filter(Objects::nonNull)
         .filter(NfiDropdown::isOpen)
         .forEach(var4x -> var4x.renderPopup(var1, var2, var3, var4));
      if (this.feedbackSoundControl != null) {
         this.feedbackSoundControl.renderPopup(var1, var2, var3, var4, this.field_146295_m);
      }

      var5 = this.openPicker();
      if (var5 != null) {
         var5.layoutPopup(this.field_146294_l, this.field_146295_m);
         var5.renderPopup(var1, var2, var3, var4, this.theme.text);
      }
   }

   private NfiSearchDropdown.Page<String> soundIdPage(String var1, int var2, int var3) {
      String var4 = var1 == null ? "" : var1.trim().toLowerCase(Locale.ROOT);
      return new NfiSearchDropdown.Page<>(
         ForgeRegistries.SOUND_EVENTS
            .getKeys()
            .stream()
            .<String>map(ResourceLocation::toString)
            .filter(var1x -> var4.isEmpty() || var1x.toLowerCase(Locale.ROOT).contains(var4))
            .sorted()
            .skip(var2)
            .limit(var3)
            .collect(Collectors.toList())
      );
   }

   private String soundSubtitle(String var1) {
      ResourceLocation var2 = ClientInteractionFeedback.soundId(var1);
      if (var2 == null) {
         return null;
      } else {
         SoundEventAccessor var3 = this.field_146297_k.func_147118_V().func_184398_a(var2);
         return var3 != null && var3.func_188712_c() != null ? var3.func_188712_c().func_150254_d() : null;
      }
   }

   private void previewSound(String var1) {
      long var2 = Minecraft.func_71386_F();
      if (soundPreviewReady(this.lastSoundPreviewAt, var2)) {
         ResourceLocation var4 = ClientInteractionFeedback.soundId(var1);
         if (var4 != null) {
            this.stopSoundPreview();
            this.lastSoundPreview = ClientInteractionFeedback.play(var4, this.feedbackPitchDraft, this.feedbackVolumeDraft);
            if (this.lastSoundPreview != null) {
               this.lastSoundPreviewAt = var2;
            }
         }
      }
   }

   @Override
   public void func_146281_b() {
      this.stopSoundPreview();
      this.drawEngine.clearTextureCache();
      ConfigManager.getInstance().setDraftDirty(false);
      super.func_146281_b();
   }

   private void stopSoundPreview() {
      if (this.lastSoundPreview != null) {
         this.field_146297_k.func_147118_V().func_147683_b(this.lastSoundPreview);
         this.lastSoundPreview = null;
      }
   }

   static boolean soundPreviewReady(long var0, long var2) {
      return var2 - var0 >= 200L;
   }

   private boolean draftDiffersFrom(NeoFavoriteItemsConfig var1) {
      NeoFavoriteItemsConfig.Overlay var2 = var1.overlay;
      return !this.activeLayersEqual(var2)
         || this.showVisualFeedbackDraft != var1.feedback.showVisualFeedback
         || this.playSoundFeedbackDraft != var1.feedback.playSoundFeedback
         || !Objects.equals(this.feedbackSoundDraft, var1.feedback.feedbackSound)
         || Float.compare(this.feedbackVolumeDraft, var1.feedback.feedbackVolume) != 0
         || Float.compare(this.feedbackPitchDraft, var1.feedback.feedbackPitch) != 0
         || !Objects.equals(this.theme.name(), var1.feedback.uiTheme);
   }

   private boolean activeLayersEqual(NeoFavoriteItemsConfig.Overlay var1) {
      return layersEqual(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.NORMAL), var1.lockedLayers)
         && layersEqual(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.CTRL), var1.bypassLayers)
         && layersEqual(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.ALT), var1.lockableLayers)
         && layersEqual(this.layerDrafts.get(NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE), var1.unlockableLayers);
   }

   private static boolean layersEqual(List<OverlayProfileConfig> var0, List<OverlayProfileConfig> var1) {
      if (var0 != null && var1 != null && var0.size() == var1.size()) {
         for (int var2 = 0; var2 < var0.size(); var2++) {
            if (!((OverlayProfileConfig)var0.get(var2)).sameValues((OverlayProfileConfig)var1.get(var2))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void renderPreview(NfiGraphics var1, int var2, int var3) {
      NeoFavoriteItemsConfigScreen.PreviewMode var4 = Nfi.bypassHeld()
         ? NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
         : (Nfi.lockHeld() ? NeoFavoriteItemsConfigScreen.PreviewMode.ALT : this.previewMode);
      OverlayMode var5 = var4 == NeoFavoriteItemsConfigScreen.PreviewMode.CTRL
         ? OverlayMode.BYPASS_LOCKED
         : (
            var4 == NeoFavoriteItemsConfigScreen.PreviewMode.ALT
               ? OverlayMode.LOCKABLE
               : (var4 == NeoFavoriteItemsConfigScreen.PreviewMode.UNLOCKABLE ? OverlayMode.UNLOCKABLE : OverlayMode.LOCKED)
         );
      NfiUiRenderer.panel(var1, var2 - 6, var3 - 6, 102, 66);
      var1.fill(var2 - 5, var3 - 5, var2 + 95, var3 + 59, this.theme.well);

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var7 = 0; var7 < 5; var7++) {
            int var8 = var2 + var7 * 18;
            int var9 = var3 + var6 * 18;
            var1.fill(var8, var9, var8 + 18, var9 + 18, -7631989);
            var1.fill(var8 + 1, var9 + 1, var8 + 17, var9 + 17, -13158601);
            if (var6 == 1 && var7 == 2) {
               SlotRenderTarget var10 = SlotRenderTarget.standard(LogicalSlotIndex.of(0), true, var8 + 1, var9 + 1);
               OverlayProfile var11 = this.draftRenderProfile(var5, var4);
               this.drawEngine.renderOne(var1, var10, var11, OverlayRenderPhase.BELOW_ITEM);
               var1.renderItem(new ItemStack(Items.field_151045_i), var8 + 1, var9 + 1);
               this.drawEngine.renderOne(var1, var10, var11, OverlayRenderPhase.ABOVE_ITEM);
            }
         }
      }
   }

   private OverlayProfile draftRenderProfile(OverlayMode var1, NeoFavoriteItemsConfigScreen.PreviewMode var2) {
      ArrayList var3 = new ArrayList();

      for (OverlayProfileConfig var5 : this.activeLayersFor(var2)) {
         var3.addAll(OverlayProfile.fromConfig(var1, var5, this.lockedProfile.opacity).layers());
      }

      var3.sort(Comparator.comparingInt(OverlayLayer::zIndex));
      return new OverlayProfile(var1, var3);
   }

   private List<OverlayProfileConfig> activeLayersFor(NeoFavoriteItemsConfigScreen.PreviewMode var1) {
      return this.layerDrafts.getOrDefault(var1, Arrays.asList());
   }

   private static enum ConfigPage {
      RENDERING,
      CLIENT_LOGIC,
      PROTECTION,
      SERVER_RULES,
      DIAGNOSTICS;
   }

   private static final class LayerControlSet {
      private final NfiButton refresh;
      private final NfiCycleButton<OverlayMaterialMode> style;
      private final NfiDropdown<String> material;
      private final NfiCycleButton<OverlayColorMode> colorMode;
      private final NfiCycleButton<OverlayProfileConfig.OpacityBehavior> opacityBehavior;
      private final NfiCycleButton<OverlayPlacement.Anchor> anchor;
      private final NfiSlider opacity;
      private final NfiColorPicker colorPicker;
      private final NfiNumberField<Float> offsetX;
      private final NfiNumberField<Float> offsetY;
      private final NfiNumberField<Float> width;
      private final NfiNumberField<Float> height;
      private final NfiNumberField<Float> scale;
      private final NfiNumberField<Float> rotation;
      private final NfiNumberField<Float> zIndex;
      private final NfiToggle overflow;
      private final NfiToggle clip;

      public LayerControlSet(
         NfiButton var1,
         NfiCycleButton<OverlayMaterialMode> var2,
         NfiDropdown<String> var3,
         NfiCycleButton<OverlayColorMode> var4,
         NfiCycleButton<OverlayProfileConfig.OpacityBehavior> var5,
         NfiCycleButton<OverlayPlacement.Anchor> var6,
         NfiSlider var7,
         NfiColorPicker var8,
         NfiNumberField<Float> var9,
         NfiNumberField<Float> var10,
         NfiNumberField<Float> var11,
         NfiNumberField<Float> var12,
         NfiNumberField<Float> var13,
         NfiNumberField<Float> var14,
         NfiNumberField<Float> var15,
         NfiToggle var16,
         NfiToggle var17
      ) {
         this.refresh = var1;
         this.style = var2;
         this.material = var3;
         this.colorMode = var4;
         this.opacityBehavior = var5;
         this.anchor = var6;
         this.opacity = var7;
         this.colorPicker = var8;
         this.offsetX = var9;
         this.offsetY = var10;
         this.width = var11;
         this.height = var12;
         this.scale = var13;
         this.rotation = var14;
         this.zIndex = var15;
         this.overflow = var16;
         this.clip = var17;
      }

      public NfiButton refresh() {
         return this.refresh;
      }

      public NfiCycleButton<OverlayMaterialMode> style() {
         return this.style;
      }

      public NfiDropdown<String> material() {
         return this.material;
      }

      public NfiCycleButton<OverlayColorMode> colorMode() {
         return this.colorMode;
      }

      public NfiCycleButton<OverlayProfileConfig.OpacityBehavior> opacityBehavior() {
         return this.opacityBehavior;
      }

      public NfiCycleButton<OverlayPlacement.Anchor> anchor() {
         return this.anchor;
      }

      public NfiSlider opacity() {
         return this.opacity;
      }

      public NfiColorPicker colorPicker() {
         return this.colorPicker;
      }

      public NfiNumberField<Float> offsetX() {
         return this.offsetX;
      }

      public NfiNumberField<Float> offsetY() {
         return this.offsetY;
      }

      public NfiNumberField<Float> width() {
         return this.width;
      }

      public NfiNumberField<Float> height() {
         return this.height;
      }

      public NfiNumberField<Float> scale() {
         return this.scale;
      }

      public NfiNumberField<Float> rotation() {
         return this.rotation;
      }

      public NfiNumberField<Float> zIndex() {
         return this.zIndex;
      }

      public NfiToggle overflow() {
         return this.overflow;
      }

      public NfiToggle clip() {
         return this.clip;
      }

      @Override
      public int hashCode() {
         return Objects.hash(
            this.refresh,
            this.style,
            this.material,
            this.colorMode,
            this.opacityBehavior,
            this.anchor,
            this.opacity,
            this.colorPicker,
            this.offsetX,
            this.offsetY,
            this.width,
            this.height,
            this.scale,
            this.rotation,
            this.zIndex,
            this.overflow,
            this.clip
         );
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof NeoFavoriteItemsConfigScreen.LayerControlSet)) {
            return false;
         } else {
            NeoFavoriteItemsConfigScreen.LayerControlSet var2 = (NeoFavoriteItemsConfigScreen.LayerControlSet)var1;
            return Objects.equals(this.refresh, var2.refresh)
               && Objects.equals(this.style, var2.style)
               && Objects.equals(this.material, var2.material)
               && Objects.equals(this.colorMode, var2.colorMode)
               && Objects.equals(this.opacityBehavior, var2.opacityBehavior)
               && Objects.equals(this.anchor, var2.anchor)
               && Objects.equals(this.opacity, var2.opacity)
               && Objects.equals(this.colorPicker, var2.colorPicker)
               && Objects.equals(this.offsetX, var2.offsetX)
               && Objects.equals(this.offsetY, var2.offsetY)
               && Objects.equals(this.width, var2.width)
               && Objects.equals(this.height, var2.height)
               && Objects.equals(this.scale, var2.scale)
               && Objects.equals(this.rotation, var2.rotation)
               && Objects.equals(this.zIndex, var2.zIndex)
               && Objects.equals(this.overflow, var2.overflow)
               && Objects.equals(this.clip, var2.clip);
         }
      }
   }

   private static enum PreviewMode {
      NORMAL,
      CTRL,
      ALT,
      UNLOCKABLE;
   }
}
