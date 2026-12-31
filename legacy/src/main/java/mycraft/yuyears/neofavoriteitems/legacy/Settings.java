package mycraft.yuyears.neofavoriteitems.legacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

final class Settings {
   final File file;
   boolean guard = true;
   boolean drop = true;
   boolean hud = true;
   boolean empty = true;
   boolean sound = true;
   boolean sync = false;
   int style;

   Settings(File var1) {
      this.file = var1;
      if (!this.file.isFile()) {
         this.save();
      } else {
         Properties var2 = new Properties();

         try (FileInputStream var3 = new FileInputStream(var1)) {
            var2.load(var3);
            this.guard = Boolean.parseBoolean(var2.getProperty("guard", "true"));
            this.drop = Boolean.parseBoolean(var2.getProperty("drop", "true"));
            this.hud = Boolean.parseBoolean(var2.getProperty("hud", "true"));
            this.empty = Boolean.parseBoolean(var2.getProperty("empty", "true"));
            this.sound = Boolean.parseBoolean(var2.getProperty("sound", "true"));
            this.sync = Boolean.parseBoolean(var2.getProperty("mirrorBogoLocks", "false"));
            this.style = Math.max(0, Math.min(4, Integer.parseInt(var2.getProperty("style", "0"))));
         } catch (Exception var16) {
            Nfi.LOG.warn("Unable to load NFI settings", var16);
         }
      }
   }

   void save() {
      this.file.getParentFile().mkdirs();
      Properties var1 = new Properties();
      var1.put("guard", "" + this.guard);
      var1.put("drop", "" + this.drop);
      var1.put("hud", "" + this.hud);
      var1.put("empty", "" + this.empty);
      var1.put("sound", "" + this.sound);
      var1.put("style", "" + this.style);
      var1.put("mirrorBogoLocks", "" + this.sync);

      try (FileOutputStream var2 = new FileOutputStream(this.file)) {
         var1.store(var2, "Neo Favorite Items / Forge 1.12.2");
      } catch (IOException var15) {
         Nfi.LOG.warn("Could not save NFI settings", var15);
      }
   }
}
