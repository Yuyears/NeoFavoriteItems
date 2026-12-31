package mycraft.yuyears.neofavoriteitems.client.ui;

public enum NfiUiTheme {
   DEFAULT(-1073758005, -16777216, -3295555, -419430401, -1059363, -32859),
   DARK(-1090519040, -1, -12632257, -14341583, -16185079, -7686920),
   BLUE(-1081618709, -16777216, -5453870, -419430401, -2757129, -13530955);

   public final int background;
   public final int text;
   public final int shadow;
   public final int control;
   public final int well;
   public final int accent;

   private NfiUiTheme(int var3, int var4, int var5, int var6, int var7, int var8) {
      this.background = var3;
      this.text = var4;
      this.shadow = var5;
      this.control = var6;
      this.well = var7;
      this.accent = var8;
   }
}
