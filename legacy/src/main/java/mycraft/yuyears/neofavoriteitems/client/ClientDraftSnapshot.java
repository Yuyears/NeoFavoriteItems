package mycraft.yuyears.neofavoriteitems.client;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.OverlayProfileConfig;

final class ClientDraftSnapshot {
   private final OverlayProfileConfig locked;
   private final OverlayProfileConfig bypass;
   private final OverlayProfileConfig lockable;
   private final OverlayProfileConfig unlockable;
   private final List<OverlayProfileConfig> lockedLayers;
   private final List<OverlayProfileConfig> bypassLayers;
   private final List<OverlayProfileConfig> lockableLayers;
   private final List<OverlayProfileConfig> unlockableLayers;
   private final boolean visual;
   private final boolean sound;
   private final String soundId;
   private final String theme;
   private final float volume;
   private final float pitch;

   private ClientDraftSnapshot(NeoFavoriteItemsConfig var1) {
      this.locked = var1.overlay.locked.copy();
      this.bypass = var1.overlay.bypass.copy();
      this.lockable = var1.overlay.lockable.copy();
      this.unlockable = var1.overlay.unlockable.copy();
      this.lockedLayers = new ArrayList<>(var1.overlay.lockedLayers).stream().map(OverlayProfileConfig::copy).collect(Collectors.toList());
      this.bypassLayers = new ArrayList<>(var1.overlay.bypassLayers).stream().map(OverlayProfileConfig::copy).collect(Collectors.toList());
      this.lockableLayers = new ArrayList<>(var1.overlay.lockableLayers).stream().map(OverlayProfileConfig::copy).collect(Collectors.toList());
      this.unlockableLayers = new ArrayList<>(var1.overlay.unlockableLayers).stream().map(OverlayProfileConfig::copy).collect(Collectors.toList());
      this.visual = var1.feedback.showVisualFeedback;
      this.sound = var1.feedback.playSoundFeedback;
      this.soundId = var1.feedback.feedbackSound;
      this.volume = var1.feedback.feedbackVolume;
      this.pitch = var1.feedback.feedbackPitch;
      this.theme = var1.feedback.uiTheme;
   }

   static ClientDraftSnapshot capture(NeoFavoriteItemsConfig var0) {
      return new ClientDraftSnapshot(var0);
   }

   void restore(NeoFavoriteItemsConfig var1) {
      var1.overlay.locked.copyFrom(this.locked);
      var1.overlay.bypass.copyFrom(this.bypass);
      var1.overlay.lockable.copyFrom(this.lockable);
      var1.overlay.unlockable.copyFrom(this.unlockable);
      var1.overlay.lockedLayers = this.lockedLayers;
      var1.overlay.bypassLayers = this.bypassLayers;
      var1.overlay.lockableLayers = this.lockableLayers;
      var1.overlay.unlockableLayers = this.unlockableLayers;
      var1.feedback.showVisualFeedback = this.visual;
      var1.feedback.playSoundFeedback = this.sound;
      var1.feedback.feedbackSound = this.soundId;
      var1.feedback.feedbackVolume = this.volume;
      var1.feedback.feedbackPitch = this.pitch;
      var1.feedback.uiTheme = this.theme;
   }
}
