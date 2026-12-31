package mycraft.yuyears.neofavoriteitems.domain;

public final class InteractionRules {
   private InteractionRules() {
   }

   public static boolean allows(int var0, int var1, int var2, int var3) {
      return (var3 & var0) == 0 && ((var1 | var2) & var0) != 0;
   }

   public static InteractionRules.Decision decide(int var0, int var1, int var2, int var3, boolean var4, boolean var5) {
      if (var5 && var4) {
         return InteractionRules.Decision.SERVER_RESTRICTION;
      } else if ((var3 & var0) != 0) {
         return InteractionRules.Decision.SLOT_RESTRICTION;
      } else {
         return ((var2 | var1) & var0) != 0 ? InteractionRules.Decision.ALLOW : InteractionRules.Decision.DEFAULT_RESTRICTION;
      }
   }

   public static boolean pairTouches(long var0, int var2, int var3) {
      return var2 >= 0 && var2 < 9 && var3 >= 9 && var3 < 36 ? (var0 & (1L << var2 | 1L << var3)) != 0L : true;
   }

   public static enum Decision {
      ALLOW,
      SERVER_RESTRICTION,
      SLOT_RESTRICTION,
      DEFAULT_RESTRICTION;

      public boolean denied() {
         return this != ALLOW;
      }
   }
}
