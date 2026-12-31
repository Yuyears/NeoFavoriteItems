package mycraft.yuyears.neofavoriteitems.client.ui.control;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiCanvas;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValueBinding;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiWidgetGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public final class NfiDropdown<T> {
   private static final int ROW_HEIGHT = 20;
   private static final int POPUP_MARGIN = 4;
   private static final int SCROLLBAR_WIDTH = 2;
   private static final int OPTION_ACTION_WIDTH = 24;
   private final NfiValueBinding<T> binding;
   private List<T> values;
   private final Function<T, String> labelFactory;
   private final NfiButton selectionButton;
   private final List<NfiButton> optionButtons = new ArrayList<>();
   private final List<NfiButton> optionActionButtons = new ArrayList<>();
   private final NfiWidgetGroup group;
   private int firstVisible;
   private int popupRowCapacity;
   private int visibleRows;
   private boolean showEndMessage;
   private boolean open;
   private boolean popupAbove;
   private int popupLeft = Integer.MIN_VALUE;
   private int popupWidth;
   private String endMessage;
   private boolean allowEmptyOpen;
   private boolean endReached;
   private NfiDropdown.OptionRenderer<T> optionRenderer = (var0, var1x, var2x, var3x, var4x, var5x, var6x) -> {};
   private Function<T, String> optionTooltipFactory;
   private NfiDropdown.OptionAction<T> optionAction;
   private NfiCanvas optionActionCanvas;

   public NfiDropdown(int var1, int var2, int var3, int var4, NfiValueBinding<T> var5, List<T> var6, Function<T, String> var7) {
      if (var4 < 1) {
         throw new IllegalArgumentException("maxVisibleRows must be positive");
      } else {
         this.binding = var5;
         this.values = Compat.copy(var6);
         this.labelFactory = var7;
         this.popupWidth = var3;
         this.popupRowCapacity = var4;
         this.group = new NfiWidgetGroup(var1, var2);
         this.selectionButton = new NfiButton(0, 0, var3, 20, "", var1x -> this.setOpen(!this.open));
         this.selectionButton.setDropdown(true);
         this.group.addRelative(this.selectionButton, 0, 0);

         for (int var8 = 0; var8 < var4; var8++) {
            int var9 = var8;
            NfiButton var10 = new NfiButton(0, 0, var3, 20, "", var2x -> this.selectVisible(var9));
            this.optionButtons.add(var10);
            this.group.addRelative(var10, 0, 20 + var8 * 20);
            NfiButton var11 = new NfiButton(0, 0, 24, 20, "", var2x -> this.runOptionAction(var9));
            var11.setEmbeddedDropdownTrigger(true);
            var11.setSilent(true);
            this.optionActionButtons.add(var11);
         }

         this.selectionButton.active = !var6.isEmpty();
         this.setOpen(false);
         this.syncFromBinding();
      }
   }

   public NfiWidgetGroup group() {
      return this.group;
   }

   public NfiButton button() {
      return this.selectionButton;
   }

   public boolean isOpen() {
      return this.open;
   }

   public boolean containsPopup(double var1, double var3) {
      return this.open && this.isInsidePopup(var1, var3);
   }

   int scrollPosition() {
      return this.firstVisible;
   }

   int visibleRowCount() {
      return this.visibleRows;
   }

   public void open() {
      this.setOpen(true);
   }

   public void close() {
      this.setOpen(false);
   }

   public void syncFromBinding() {
      this.selectionButton.setMessage(this.values.isEmpty() ? "" : this.labelFactory.apply(this.binding.get()));
      this.refreshOptions();
   }

   public void setValues(List<T> var1) {
      this.values = Compat.copy(var1);
      this.updateVisibleWindow();
      this.selectionButton.active = this.allowEmptyOpen || !var1.isEmpty();
      this.syncFromBinding();
   }

   public void setOptionRenderer(NfiDropdown.OptionRenderer<T> var1) {
      this.optionRenderer = var1 == null ? (var0, var1x, var2, var3, var4, var5, var6) -> {} : var1;
   }

   public void setOptionTooltipFactory(Function<T, String> var1) {
      this.optionTooltipFactory = var1;
      this.refreshOptions();
   }

   public void setOptionAction(NfiCanvas var1, NfiDropdown.OptionAction<T> var2) {
      this.optionActionCanvas = var1;
      this.optionAction = var2;
      this.optionActionButtons.forEach(var1x -> var1x.setCanvas(var1));
      this.refreshOptions();
   }

   public void setPopupBounds(int var1, int var2) {
      this.popupLeft = var1;
      this.popupWidth = Math.max(this.selectionButton.getWidth(), var2);
   }

   public void syncPopupToButton() {
      this.popupLeft = this.selectionButton.getX();
      this.popupWidth = this.selectionButton.getWidth();
      this.refreshOptions();
   }

   public void setEndMessage(String var1) {
      this.endMessage = var1;
   }

   public void setEndReached(boolean var1) {
      this.endReached = var1;
      this.updateVisibleWindow();
      this.refreshOptions();
   }

   public void setAllowEmptyOpen(boolean var1) {
      this.allowEmptyOpen = var1;
      this.selectionButton.active = var1 || !this.values.isEmpty();
   }

   public void setEmbeddedTrigger(boolean var1) {
      this.selectionButton.setEmbeddedDropdownTrigger(var1);
   }

   public void layoutPopup(int var1) {
      int var2 = Math.max(1, Math.min(this.optionButtons.size(), this.values.size()) + (this.hasEndRow() ? 1 : 0));
      int var3 = Math.max(0, var1 - this.group.y() - 20 - 1);
      int var4 = Math.max(0, this.group.y() - 1);
      int var5 = var2 * 20;
      this.popupAbove = var5 > var3 && var4 > var3;
      int var6 = this.popupAbove ? var4 : var3;
      this.popupRowCapacity = Math.max(1, Math.min(var2, var6 / 20));
      this.updateVisibleWindow();

      for (int var7 = 0; var7 < this.optionButtons.size(); var7++) {
         int var8 = this.popupTop() + var7 * 20;
         int var9 = this.optionAction == null ? 0 : 24;
         this.optionButtons.get(var7).setY(var8);
         this.optionButtons.get(var7).setX(this.popupX() + 4);
         this.optionButtons.get(var7).setWidth(this.popupWidth - 8 - var9);
         this.optionActionButtons.get(var7).setY(var8);
         this.optionActionButtons.get(var7).setX(this.popupX() + this.popupWidth - 4 - 24);
      }

      this.refreshOptions();
   }

   public boolean mouseScrolled(double var1, double var3, double var5) {
      if (this.open && this.isInsidePopup(var1, var3)) {
         int var7 = this.maximumScroll();
         if (var7 <= 0) {
            return true;
         } else {
            this.firstVisible = Compat.clamp(this.firstVisible + (var5 < 0.0 ? 1 : -1), 0, var7);
            this.updateVisibleWindow();
            this.refreshOptions();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (!this.open) {
         return this.selectionButton.mouseClicked(var1, var3, var5);
      } else if (var5 == 0 && this.isInsideScrollbar(var1, var3)) {
         int var10 = this.maximumScroll();
         int var12 = this.popupTop();
         int var8 = this.popupHeight();
         this.firstVisible = Compat.clamp((int)Math.round((var3 - var12) / var8 * var10), 0, var10);
         this.updateVisibleWindow();
         this.refreshOptions();
         return true;
      } else {
         for (NfiButton var7 : this.optionActionButtons) {
            if (var7.visible && var7.mouseClicked(var1, var3, var5)) {
               return true;
            }
         }

         for (NfiButton var11 : this.optionButtons) {
            if (var11.visible && var11.mouseClicked(var1, var3, var5)) {
               return true;
            }
         }

         if (this.selectionButton.mouseClicked(var1, var3, var5)) {
            return true;
         } else if (this.isInsidePopup(var1, var3)) {
            return true;
         } else {
            this.close();
            return true;
         }
      }
   }

   public boolean keyPressed(int var1) {
      if (!this.open) {
         return false;
      } else if (var1 == 1) {
         this.close();
         return true;
      } else {
         int var2 = Math.max(0, this.values.indexOf(this.binding.get()));
         if ((var1 == 208 || var1 == 200) && !this.values.isEmpty()) {
            var2 = Compat.clamp(var2 + (var1 == 208 ? 1 : -1), 0, this.values.size() - 1);
            this.binding.set(this.values.get(var2));
            this.reveal(var2);
            this.syncFromBinding();
            return true;
         } else if (var1 != 28 && var1 != 156) {
            return false;
         } else {
            this.close();
            return true;
         }
      }
   }

   public void renderPopup(NfiGraphics var1, int var2, int var3, float var4) {
      if (this.open) {
         int var5 = this.popupHeight();
         int var6 = this.popupTop();
         GlStateManager.func_179094_E();
         GlStateManager.func_179109_b(0.0F, 0.0F, 500.0F);
         NfiUiRenderer.panel(var1, this.popupX(), var6 - 1, this.popupWidth, var5 + 2);

         for (int var7 = 0; var7 < this.visibleRows; var7++) {
            NfiButton var8 = this.optionButtons.get(var7);
            var8.render(var1, var2, var3, var4);
            int var9 = this.firstVisible + var7;
            if (var9 < this.values.size()) {
               Object var10 = this.values.get(var9);
               this.optionRenderer.render(var1, (T)var10, var8.getX(), var8.getY(), var8.getWidth(), 20, Objects.equals(var10, this.binding.get()));
               NfiButton var11 = this.optionActionButtons.get(var7);
               if (var11.visible) {
                  var11.render(var1, var2, var3, var4);
               }
            }
         }

         this.renderScrollbar(var1, var6);
         if (this.showEndMessage) {
            NfiUiRenderer.centeredText(
               var1,
               Minecraft.func_71410_x().field_71466_p,
               this.endMessage,
               this.popupX() + this.popupWidth / 2,
               var6 + this.visibleRows * 20 + 3,
               NfiUiRenderer.controlTextColor(true)
            );
         }

         GlStateManager.func_179121_F();
      }
   }

   public void renderPopupBackground(NfiGraphics var1, int var2) {
      this.renderPopup(var1, Integer.MIN_VALUE, Integer.MIN_VALUE, 0.0F);
   }

   private void selectVisible(int var1) {
      int var2 = this.firstVisible + var1;
      if (var2 < this.values.size()) {
         this.binding.set(this.values.get(var2));
         this.selectionButton.setMessage(this.labelFactory.apply(this.binding.get()));
         this.close();
      }
   }

   private void setOpen(boolean var1) {
      this.open = var1;
      this.selectionButton.setSelected(var1);
      this.refreshOptions();
   }

   private void refreshOptions() {
      for (int var1 = 0; var1 < this.optionButtons.size(); var1++) {
         int var2 = this.firstVisible + var1;
         NfiButton var3 = this.optionButtons.get(var1);
         var3.visible = this.open && var1 < this.visibleRows && var2 < this.values.size();
         NfiButton var4 = this.optionActionButtons.get(var1);
         var4.visible = var3.visible && this.optionAction != null && this.optionActionCanvas != null;
         var4.active = this.selectionButton.active;
         if (var2 < this.values.size()) {
            var3.setMessage(this.labelFactory.apply(this.values.get(var2)));
            var3.setSelected(Objects.equals(this.values.get(var2), this.binding.get()));
            String var5 = this.optionTooltipFactory == null ? null : this.optionTooltipFactory.apply(this.values.get(var2));
            var3.setTooltip(var5 == null ? null : var5);
         } else {
            var3.setTooltip(null);
         }
      }
   }

   private void reveal(int var1) {
      if (var1 < this.firstVisible) {
         this.firstVisible = var1;
      }

      if (var1 >= this.firstVisible + this.visibleRows) {
         this.firstVisible = var1 - Math.max(1, this.visibleRows) + 1;
      }

      this.updateVisibleWindow();
   }

   private boolean isInsidePopup(double var1, double var3) {
      int var5 = this.popupTop();
      return var1 >= this.popupX() && var1 < this.popupX() + this.popupWidth && var3 >= var5 && var3 < var5 + this.popupHeight();
   }

   private boolean isInsideScrollbar(double var1, double var3) {
      return this.maximumScroll() > 0 && var1 >= this.popupX() + this.popupWidth - 4 && this.isInsidePopup(var1, var3);
   }

   private int popupTop() {
      return this.popupAbove ? this.group.y() - this.popupHeight() : this.group.y() + 20;
   }

   private int popupHeight() {
      return (this.visibleRows + (this.showEndMessage ? 1 : 0)) * 20;
   }

   private boolean hasEndRow() {
      return this.endMessage != null && this.endReached;
   }

   private int totalRows() {
      return this.values.size() + (this.hasEndRow() ? 1 : 0);
   }

   private int maximumScroll() {
      return Math.max(0, this.totalRows() - this.popupRowCapacity);
   }

   private void updateVisibleWindow() {
      this.firstVisible = Compat.clamp(this.firstVisible, 0, this.maximumScroll());
      this.showEndMessage = this.hasEndRow() && this.firstVisible + this.popupRowCapacity > this.values.size();
      int var1 = this.popupRowCapacity - (this.showEndMessage ? 1 : 0);
      this.visibleRows = Math.min(this.optionButtons.size(), Math.min(Math.max(0, this.values.size() - this.firstVisible), Math.max(0, var1)));
   }

   private int popupX() {
      return this.popupLeft == Integer.MIN_VALUE ? this.group.x() : this.popupLeft;
   }

   private void renderScrollbar(NfiGraphics var1, int var2) {
      int var3 = this.maximumScroll();
      if (var3 > 0) {
         int var4 = this.popupHeight();
         int var5 = this.popupX() + this.popupWidth - 3;
         int var6 = Math.max(8, var4 * this.popupRowCapacity / this.totalRows());
         int var7 = var2 + (int)Math.round((double)this.firstVisible / var3 * (var4 - var6));
         var1.fill(var5, var2, var5 + 2, var2 + var4, NfiUiRenderer.scrollbarTrackColor());
         var1.fill(var5, var7, var5 + 2, var7 + var6, NfiUiRenderer.scrollbarColor());
      }
   }

   private void runOptionAction(int var1) {
      int var2 = this.firstVisible + var1;
      if (this.optionAction != null && var2 < this.values.size()) {
         this.optionAction.run(this.values.get(var2));
      }
   }

   @FunctionalInterface
   public interface OptionAction<T> {
      void run(T var1);
   }

   @FunctionalInterface
   public interface OptionRenderer<T> {
      void render(NfiGraphics var1, T var2, int var3, int var4, int var5, int var6, boolean var7);
   }
}
