package mycraft.yuyears.neofavoriteitems;
import java.util.*;
public final class Compat {
    public static int clamp(int v,int a,int b){return Math.max(a,Math.min(v,b));}
    public static double clamp(double v,double a,double b){return Math.max(a,Math.min(v,b));}
    public static float clamp(float v,float a,float b){return Math.max(a,Math.min(v,b));}
    public static <T> List<T> copy(Collection<? extends T> values){return Collections.unmodifiableList(new ArrayList<T>(values));}
}
