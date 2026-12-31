package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraftforge.common.ForgeVersion;
import org.apache.logging.log4j.LogManager;

public final class Audit {
   static final int LIMIT = 32;
   private static final Deque<Audit.Event> events = new ArrayDeque<>();
   private static final String HEADER = "NFI diagnostic archive v1";
   private static long serial;

   public static synchronized void log(String var0, boolean var1) {
      log(var0, var1, null);
   }

   public static synchronized void log(String var0, boolean var1, Throwable var2) {
      if (!COMMUNITY_FEATURES) return;
      long var3 = System.currentTimeMillis();

      for (Audit.Event var6 : events) {
         if (var6.what.equals(var0) && var6.warn == var1 && var3 - var6.last < 2000L) {
            if (!var1 && Policy.client.trace && !var6.traced) {
               LogManager.getLogger("NFI").info(var0);
            }

            var6.traced = Policy.client.trace;
            var6.count++;
            var6.last = var3;
            events.remove(var6);
            events.addFirst(var6);
            return;
         }
      }

      Audit.Event var7 = new Audit.Event(var0, var1, var3);
      var7.traced = Policy.client.trace;
      events.addFirst(var7);
      if (events.size() > 32) {
         events.removeLast();
      }

      if (var1) {
         LogManager.getLogger("NFI").warn(var0, var2);
         if (Vault.root != null && Policy.client.autoReport()) {
            write("自动", var2);
         }
      } else if (Policy.client.trace) {
         LogManager.getLogger("NFI").info(var0);
      }
   }

   public static synchronized List<String> recent() {
      ArrayList var0 = new ArrayList();

      for (Audit.Event var2 : events) {
         var0.add(var2.toString());
      }

      return var0;
   }

   private static List<Path> archives(Path var0) throws IOException {
      ArrayList var1 = new ArrayList();
      if (!Files.isDirectory(var0, LinkOption.NOFOLLOW_LINKS)) {
         return var1;
      } else {
         try (DirectoryStream<Path> var2 = Files.newDirectoryStream(var0, "nfi-*.txt")) {
            for (Path var5 : var2) {
               if (var5.getFileName().toString().matches("nfi-[0-9]{16}\\.txt") && Files.isRegularFile(var5, LinkOption.NOFOLLOW_LINKS)) {
                  try (BufferedReader var6 = Files.newBufferedReader(var5, StandardCharsets.UTF_8)) {
                     if ("NFI diagnostic archive v1".equals(var6.readLine())) {
                        var1.add(var5);
                     }
                  } catch (IOException var34) {
                  }
               }
            }
         }

         Collections.sort(var1);
         return var1;
      }
   }

   public static synchronized int count() {
      try {
         return archives(Vault.root.resolve("diagnostics")).size();
      } catch (IOException var1) {
         return -1;
      }
   }

   public static synchronized boolean export() {
      if (!COMMUNITY_FEATURES) return false;
      return write("手动", null);
   }

   private static boolean write(String var0, Throwable var1) {
      Path var2 = null;

      boolean var4;
      try {
         Path var3 = Vault.root.resolve("diagnostics");
         Files.createDirectories(var3);
         if (!Files.isDirectory(var3, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Not a local diagnostics folder");
         }

         List var20 = archives(var3);
         if (!var20.isEmpty()) {
            serial = Math.max(serial, Long.parseLong(((Path)var20.get(var20.size() - 1)).getFileName().toString().substring(4, 20)));
         }

         serial = Math.max(serial + 1L, System.currentTimeMillis() * 1000L);
         Path var5 = var3.resolve(String.format(Locale.ROOT, "nfi-%016d.txt", serial));
         StringWriter var6 = new StringWriter();
         PrintWriter var7 = new PrintWriter(var6);
         var7.println("NFI diagnostic archive v1");
         var7.println(var0 + " " + new Date());
         var7.println("NFI " + Entry.VERSION + " | Minecraft 1.12.2 | Java " + System.getProperty("java.version"));
         var7.println("Forge " + ForgeVersion.getVersion() + " | tier=" + Policy.client.tier);

         for (String var9 : recent()) {
            var7.println(var9);
         }

         if (var1 != null) {
            var1.printStackTrace(var7);
         }

         var7.flush();
         var2 = Files.createTempFile(var3, ".report-", ".tmp");
         Files.write(var2, var6.toString().getBytes(StandardCharsets.UTF_8));
         Files.move(var2, var5);
         var2 = null;

         while (var20.size() >= 32) {
            Files.deleteIfExists((Path)var20.remove(0));
         }

         return true;
      } catch (RuntimeException | IOException var18) {
         LogManager.getLogger("NFI").warn("Cannot save diagnostics", var18);
         var4 = false;
      } finally {
         if (var2 != null) {
            try {
               Files.deleteIfExists(var2);
            } catch (IOException var17) {
            }
         }
      }

      return var4;
   }

   private static final class Event {
      final String what;
      final String time;
      final boolean warn;
      long last;
      boolean traced;
      int count = 1;

      Event(String var1, boolean var2, long var3) {
         this.what = var1;
         this.warn = var2;
         this.last = var3;
         this.time = new SimpleDateFormat("HH:mm:ss").format(new Date(var3));
      }

      @Override
      public String toString() {
         return this.time + "  " + this.what + (this.count == 1 ? "" : " ×" + this.count);
      }
   }
}
