package mycraft.yuyears.neofavoriteitems.legacy;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

final class OptionsScreen extends GuiScreen {
   final GuiScreen parent;
   final Nfi mod;
   final Settings s;

   OptionsScreen(Nfi var1, GuiScreen var2) {
      this.mod = var1;
      this.parent = var2;
      this.s = var1.options;
   }

   String tr(String var1, Object... var2) {
      return I18n.func_135052_a("nfi." + var1, var2);
   }

   String title(int var1) {
      if (var1 == 0) {
         return this.tr("style") + "  " + this.tr("style" + this.s.style);
      } else if (var1 == 7) {
         return I18n.func_135052_a("gui.done", new Object[0]);
      } else {
         boolean var2 = new boolean[]{false, this.s.guard, this.s.drop, this.s.empty, this.s.hud, this.s.sound, this.s.sync}[var1];
         return this.tr("setting" + var1) + "  " + this.tr(var2 ? "on" : "off");
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      int var1 = Math.min(278, this.field_146294_l - 12);
      int var2 = (this.field_146294_l - var1) / 2;
      int var3 = this.field_146295_m / 2 - 51;

      for (int var4 = 0; var4 < 8; var4++) {
         GuiButton var5 = new GuiButton(var4, var2 + var4 % 2 * (var1 / 2 + 2), var3 + var4 / 2 * 24, var1 / 2 - 2, 20, this.title(var4));
         if (var4 == 6) {
            var5.field_146124_l = this.mod.sorting.available() && this.field_146297_k.func_71401_C() != null;
         }

         this.field_146292_n.add(var5);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      this.func_146276_q_();
      int var4 = this.field_146294_l / 2;
      int var5 = this.field_146295_m / 2;
      this.func_73732_a(this.field_146289_q, this.tr("category") + "   /   1.12.2", var4, var5 - 87, -12686);
      this.func_73732_a(
         this.field_146289_q,
         this.tr("help", GameSettings.func_74298_c(Nfi.lock.func_151463_i()), GameSettings.func_74298_c(Nfi.bypass.func_151463_i())),
         var4,
         var5 - 68,
         16777215
      );
      super.func_73863_a(var1, var2, var3);

      try (Markers var6 = new Markers()) {
         var6.lock(var4 - 70, var5 + 54, this.s.style, false);
         var6.preview(var4 - 8, var5 + 54, false);
         var6.preview(var4 + 52, var5 + 54, true);
      }

      this.func_73732_a(this.field_146289_q, this.tr("note"), var4, var5 + 80, 11517897);
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 0:
            this.s.style = (this.s.style + 1) % 5;
            break;
         case 1:
            this.s.guard = !this.s.guard;
            break;
         case 2:
            this.s.drop = !this.s.drop;
            break;
         case 3:
            this.s.empty = !this.s.empty;
            break;
         case 4:
            this.s.hud = !this.s.hud;
            break;
         case 5:
            this.s.sound = !this.s.sound;
            break;
         case 6:
            this.s.sync = !this.s.sync;
            break;
         case 7:
            this.field_146297_k.func_147108_a(this.parent);
            return;
      }

      var1.field_146126_j = this.title(var1.field_146127_k);
      this.s.save();
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1 || var2 == this.mod.settings.func_151463_i()) {
         this.field_146297_k.func_147108_a(this.parent);
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
