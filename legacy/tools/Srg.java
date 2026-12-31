// Adapted from QiuShuo2233/Neo_favorite_items_Unofficial ba0ff6b, GPL-3.0.
import java.util.*;
import java.io.*;
import java.util.zip.*;
import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
public class Srg extends Remapper{
 Map<String,String> names=new HashMap<>(), members=new HashMap<>();
 public String map(String n){return names.getOrDefault(n,n);}
 public String mapFieldName(String o,String n,String d){return members.getOrDefault(o+" "+n,n);}
 public String mapMethodName(String o,String n,String d){return members.getOrDefault(o+" "+n+" "+d,n);}
 public static void main(String[] a)throws Exception{new Srg().run(a);}
 void run(String[] a)throws Exception{
  for(String line:Files.readAllLines(Paths.get(a[0]))){
   String[] parts=line.split(" ");
   if(parts[0].equals("CL:")) names.put(parts[1],parts[2]);
   if(parts[0].equals("FD:") || parts[0].equals("MD:")){
    boolean method=parts[0].equals("MD:");
    String source=parts[1], target=parts[method?3:2];
    int split=source.lastIndexOf('/');
    String key=source.substring(0,split)+" "+source.substring(split+1);
    members.put(method?key+" "+parts[2]:key,target.substring(target.lastIndexOf('/')+1));
   }
  }
  try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(a[1]))){
   for(int k=2;k<a.length;k++)try(ZipFile f=new ZipFile(a[k])){
    for(ZipEntry e:Collections.list(f.entries())){
     if(!e.getName().endsWith(".class"))continue;
     ClassReader r=new ClassReader(f.getInputStream(e));ClassWriter w=new ClassWriter(0);
     r.accept(new ClassRemapper(w,this),ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
     // Public methods patched into vanilla types by Forge 14.23.5. No game classes ship in the mod.
     String type=map(r.getClassName());
     if(type.equals("net/minecraft/inventory/Slot")) w.visitMethod(1,"getSlotIndex","()I",null,null).visitEnd();
     if(type.equals("net/minecraft/client/gui/inventory/GuiContainer")){
       for(String n:new String[]{"getGuiLeft","getGuiTop"}) w.visitMethod(1,n,"()I",null,null).visitEnd();
       w.visitMethod(1,"getSlotUnderMouse","()Lnet/minecraft/inventory/Slot;",null,null).visitEnd();
     }
     z.putNextEntry(new ZipEntry(map(r.getClassName())+".class"));z.write(w.toByteArray());
    }
   }
  }
 }
}
