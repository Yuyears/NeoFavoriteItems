package mycraft.yuyears.neofavoriteitems.render;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import mycraft.yuyears.neofavoriteitems.DebugLogger;

public final class CustomAssetRegistry {
   private static final Set<String> SUPPORTED_EXTENSIONS = new HashSet<>(Arrays.asList("png", "jpg", "jpeg"));
   private final Path directory;
   private List<CustomAssetEntry> entries = Arrays.asList();

   public CustomAssetRegistry(Path var1) {
      this.directory = var1.resolve("NFI Assets");
   }

   public Path directory() {
      return this.directory;
   }

   public synchronized List<CustomAssetEntry> refresh() {
      try {
         Files.createDirectories(this.directory);

         try (Stream<Path> var1 = Files.list(this.directory)) {
            this.entries = var1.filter(var0 -> Files.isRegularFile(var0))
               .map(this::toEntry)
               .filter(Objects::nonNull)
               .sorted(Comparator.comparing(CustomAssetEntry::id, String.CASE_INSENSITIVE_ORDER).thenComparing(CustomAssetEntry::id))
               .collect(Collectors.toList());
         }
      } catch (RuntimeException | IOException var14) {
         DebugLogger.warn("Custom asset scan failed: directory={} error={}", this.directory, var14.toString());
         this.entries = Arrays.asList();
      }

      return this.entries;
   }

   public synchronized List<CustomAssetEntry> entries() {
      return this.entries;
   }

   public synchronized String resolveOrDefault(String var1, String var2) {
      return this.find(var1) == null ? var2 : var1;
   }

   public synchronized CustomAssetEntry find(String var1) {
      return var1 == null ? null : this.entries.stream().filter(var1x -> var1x.id().equals(var1)).findFirst().orElse(null);
   }

   private CustomAssetEntry toEntry(Path var1) {
      String var2 = var1.getFileName().toString();
      int var3 = var2.lastIndexOf(46);
      if (var3 > 0 && var3 != var2.length() - 1) {
         String var4 = var2.substring(var3 + 1).toLowerCase(Locale.ROOT);
         if (!SUPPORTED_EXTENSIONS.contains(var4)) {
            return null;
         } else {
            try {
               return new CustomAssetEntry("custom:" + var2, var2, var4, var1, Files.size(var1), Files.getLastModifiedTime(var1).toMillis());
            } catch (IOException var6) {
               DebugLogger.warn("Custom asset metadata read failed: path={} error={}", var1, var6.toString());
               return null;
            }
         }
      } else {
         return null;
      }
   }
}
