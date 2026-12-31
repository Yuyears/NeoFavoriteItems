package mycraft.yuyears.neofavoriteitems.client;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.Set;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;

public final class ConfigGuiFactory implements IModGuiFactory {
    @Override public void initialize(Minecraft minecraft) {}
    @Override public boolean hasConfigGui() { return true; }
    @Override public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() { return java.util.Collections.emptySet(); }

    @Override
    public GuiScreen createConfigGui(GuiScreen parent) {
        ServerConfigAccess.request();
        return new NeoFavoriteItemsConfigScreen(parent);
    }
}
