package mycraft.yuyears.neofavoriteitems.client;

import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class ClientInteractionFeedback {
   private static long lastDenial;

   private ClientInteractionFeedback() {
   }

   public static void toggled(boolean var0) {
      EntityPlayerSP var1 = Minecraft.func_71410_x().field_71439_g;
      if (var1 != null && ConfigManager.getInstance().getConfig().feedback.showVisualFeedback) {
         TextComponentTranslation var2 = new TextComponentTranslation(
            var0 ? "text.neo_favorite_items.slot_marked" : "text.neo_favorite_items.slot_unmarked", new Object[0]
         );
         var2.func_150256_b().func_150238_a(var0 ? TextFormatting.GOLD : TextFormatting.GRAY);
         var1.func_146105_b(var2, true);
      }
   }

   public static void playDeniedSound() {
      NeoFavoriteItemsConfig.Feedback var0 = ConfigManager.getInstance().getConfig().feedback;
      long var1 = Minecraft.func_71386_F();
      if (var0.playSoundFeedback && var1 - lastDenial >= 80L) {
         lastDenial = var1;
         configuredSound(var0, 1.0F);
      }
   }

   public static void playToggleSound(float var0) {
      NeoFavoriteItemsConfig.Feedback var1 = ConfigManager.getInstance().getConfig().feedback;
      if (var1.playSoundFeedback) {
         configuredSound(var1, var0);
      }
   }

   private static void configuredSound(NeoFavoriteItemsConfig.Feedback var0, float var1) {
      ResourceLocation var2 = soundId(var0.feedbackSound);
      play(var2 == null ? new ResourceLocation("minecraft:ui.button.click") : var2, var0.feedbackPitch * var1, var0.feedbackVolume);
   }

   static ResourceLocation soundId(String var0) {
      if (var0 != null && !var0.trim().isEmpty()) {
         try {
            ResourceLocation var1 = new ResourceLocation(var0.trim());
            return ForgeRegistries.SOUND_EVENTS.containsKey(var1) ? var1 : null;
         } catch (IllegalArgumentException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   static ISound play(ResourceLocation var0, float var1, float var2) {
      if (var0 == null) {
         return null;
      } else {
         SoundEvent var3 = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(var0);
         if (var3 == null) {
            return null;
         } else {
            PositionedSoundRecord var4 = PositionedSoundRecord.func_194007_a(var3, Compat.clamp(var1, 0.0F, 2.0F), Compat.clamp(var2, 0.0F, 1.0F));
            Minecraft.func_71410_x().func_147118_V().func_147682_a(var4);
            return var4;
         }
      }
   }
}
