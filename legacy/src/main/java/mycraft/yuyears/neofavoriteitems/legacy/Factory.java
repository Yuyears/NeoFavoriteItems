package mycraft.yuyears.neofavoriteitems.legacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;
import java.util.Set;
public final class Factory implements IModGuiFactory {
    public void initialize(Minecraft mc){}
    public boolean hasConfigGui(){return true;}
    public GuiScreen createConfigGui(GuiScreen parent){return new mycraft.yuyears.neofavoriteitems.client.NeoFavoriteItemsConfigScreen(parent);}
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories(){return java.util.Collections.emptySet();}
}
