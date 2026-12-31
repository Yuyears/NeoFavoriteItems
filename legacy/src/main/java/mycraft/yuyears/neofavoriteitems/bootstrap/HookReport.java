package mycraft.yuyears.neofavoriteitems.bootstrap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public final class HookReport {
   private static final Map<String, String> results = new ConcurrentHashMap<>();
   private static volatile Path file;
   private static final Map<String, String> structural = new LinkedHashMap<>();

   static synchronized void generic(String var0, String var1) {
      if (structural.size() < 128 && !structural.containsKey(var0)) {
         structural.put(var0, var1);
         System.out.println("[NFI] structural consumer " + var0 + " " + var1);
      }
   }

   private HookReport() {
   }

   static void record(HookAdapter var0, String var1, int var2, String var3) {
      String var4 = var1 + " " + var2 + "/" + var0.expected + (var3 != null && !var3.isEmpty() ? " " + var3.replace('\n', ' ').replace('\r', ' ') : "");
      results.put(var0.target, var4);
      if (!var1.equals("APPLIED")) {
         System.err.println("[NFI] " + (var0.core ? "ERROR " : "WARN ") + var0.target + " " + var4);
      }

      if (file != null) {
         save();
      }
   }

   public static void start(Path var0) {
      ClassLoader var1 = HookReport.class.getClassLoader();

      for (HookAdapter var3 : HookRegistry.all()) {
         boolean var4 = var3.core || var1.getResource(var3.target.replace('.', '/') + ".class") != null;
         results.putIfAbsent(var3.target, var4 ? "PENDING" : "ABSENT");
      }

      file = var0.resolve("nfi-hooks.log");
      save();
      System.out.println("[NFI] " + summary() + " | logs/nfi-hooks.log");
   }

   private static String state(HookAdapter var0) {
      return results.getOrDefault(var0.target, "PENDING");
   }

   private static boolean failed(HookAdapter var0) {
      String var1 = state(var0);
      return !var1.startsWith("APPLIED ") && !var1.equals("PENDING") && !var1.equals("ABSENT");
   }

   public static boolean degraded() {
      for (HookAdapter var1 : HookRegistry.all()) {
         if (var1.core && failed(var1)) {
            return true;
         }
      }

      return false;
   }

   public static String summary() {
      int var0 = 0;
      int var1 = 0;
      int var2 = 0;
      int var3 = 0;

      for (HookAdapter var5 : HookRegistry.all()) {
         String var6 = state(var5);
         if (var6.startsWith("APPLIED ")) {
            var0++;
         } else if (var6.equals("PENDING")) {
            var1++;
         } else if (var6.equals("ABSENT")) {
            var2++;
         } else {
            var3++;
         }
      }

      return "NFI hooks | applied=" + var0 + " pending=" + var1 + " absent=" + var2 + " failed=" + var3 + " coreDegraded=" + degraded();
   }

   public static synchronized List<String> lines() {
      ArrayList var0 = new ArrayList();
      var0.add(summary());

      for (HookAdapter var2 : HookRegistry.all()) {
         var0.add((var2.core ? "CORE " : "MOD ") + var2.target + " " + state(var2));
      }

      for (Entry var4 : structural.entrySet()) {
         var0.add("STRUCTURAL " + (String)var4.getKey() + " " + (String)var4.getValue());
      }

      return var0;
   }

   private static synchronized void save() {
      if (file != null) {
         try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines(), StandardCharsets.UTF_8);
         } catch (SecurityException | IOException var1) {
            System.err.println("[NFI] Cannot write hook report " + var1);
            file = null;
         }
      }
   }
}
