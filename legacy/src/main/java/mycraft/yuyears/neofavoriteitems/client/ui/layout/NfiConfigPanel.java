package mycraft.yuyears.neofavoriteitems.client.ui.layout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;
import net.minecraft.client.gui.FontRenderer;

public final class NfiConfigPanel {
   static final int ROW_HEIGHT = 24;
   private static final int CONTROL_LEFT_MARGIN = 6;
   private static final int CONTROL_RIGHT_MARGIN = 8;
   private final int width;
   private final int labelWidth;
   private final List<NfiConfigRow> rows = new ArrayList<>();
   private final List<NfiConfigSection> sections = new ArrayList<>();
   private final List<NfiConfigNode> rootNodes = new ArrayList<>();
   private final Set<NfiConfigRow> leftAlignedRows = new HashSet<>();
   private NfiConfigSection activeSection;
   private final List<NfiConfigSection> sectionStack = new ArrayList<>();
   private final NfiWidgetGroup group;
   private final int baseX;
   private final int baseY;
   private final Map<String, Boolean> expansionState;
   private int viewportHeight = Integer.MAX_VALUE;
   private int scrollOffset;

   public NfiConfigPanel(int var1, int var2, int var3, int var4, Map<String, Boolean> var5) {
      this.width = var3;
      this.labelWidth = var4;
      this.baseX = var1;
      this.baseY = var2;
      this.expansionState = var5;
      this.group = new NfiWidgetGroup(var1, var2);
   }

   public void add(NfiConfigRow var1) {
      var1.resize(this.controlWidth());
      this.rows.add(var1);
      if (this.activeSection != null) {
         this.activeSection.add(var1);
      } else {
         this.rootNodes.add(new NfiConfigRowNode("row." + var1.hashCode(), var1, 0));
      }

      this.reflow();
      this.refreshVisibility();
   }

   public void addLeftWidget(NfiWidget var1) {
      NfiConfigRow var2 = new NfiConfigRow("", var1);
      var2.resize(this.controlWidth());
      this.rows.add(var2);
      this.leftAlignedRows.add(var2);
      this.rootNodes.add(new NfiConfigRowNode("row." + var2.hashCode(), var2, 0));
      this.reflow();
      this.refreshVisibility();
   }

   public NfiConfigSection beginSection(String var1) {
      String var2 = this.sectionStack.isEmpty() ? "" : this.sectionStack.get(this.sectionStack.size() - 1).stableKey() + ".";
      return this.beginSection(var1, var2 + var1);
   }

   public NfiConfigSection beginSection(String var1, String var2) {
      NfiConfigSection var3 = new NfiConfigSection(var1, var2, this.sectionStack.size(), this.baseX, this.baseY);
      this.activeSection = var3;
      var3.header().setWidth(Math.max(1, this.width - 4 - var3.depth() * 12));
      var3.setChangeListener(() -> {
         this.expansionState.put(var2, var3.expanded());
         this.refreshLayout();
      });
      if (Boolean.TRUE.equals(this.expansionState.get(var2))) {
         var3.setExpandedSilently(true);
      }

      if (this.sectionStack.isEmpty()) {
         this.sections.add(var3);
         this.rootNodes.add(var3);
      } else {
         this.sectionStack.get(this.sectionStack.size() - 1).addSection(var3);
      }

      this.sectionStack.add(var3);
      this.reflow();
      return this.activeSection;
   }

   public NfiConfigSectionHandle section(String var1, String var2) {
      return new NfiConfigSectionHandle(this, this.createSection(null, var1, var2));
   }

   NfiConfigSectionHandle beginHandleChild(NfiConfigSection var1, String var2, String var3) {
      return new NfiConfigSectionHandle(this, this.createSection(var1, var2, var3));
   }

   void addToSection(NfiConfigSection var1, NfiConfigRow var2) {
      var2.resize(this.controlWidth());
      this.rows.add(var2);
      var1.add(var2);
      this.reflow();
      this.refreshVisibility();
   }

   private NfiConfigSection createSection(NfiConfigSection var1, String var2, String var3) {
      int var4 = var1 == null ? 0 : var1.depth() + 1;
      NfiConfigSection var5 = new NfiConfigSection(var2, var3, var4, this.baseX, this.baseY);
      var5.header().setWidth(Math.max(1, this.width - 4 - var4 * 12));
      var5.setChangeListener(() -> {
         this.expansionState.put(var3, var5.expanded());
         this.refreshLayout();
      });
      if (Boolean.TRUE.equals(this.expansionState.get(var3))) {
         var5.setExpandedSilently(true);
      }

      if (var1 == null) {
         this.sections.add(var5);
         this.rootNodes.add(var5);
      } else {
         var1.addSection(var5);
      }

      this.reflow();
      return var5;
   }

   public void endSection() {
      if (!this.sectionStack.isEmpty()) {
         this.sectionStack.remove(this.sectionStack.size() - 1);
      }

      this.activeSection = this.sectionStack.isEmpty() ? null : this.sectionStack.get(this.sectionStack.size() - 1);
   }

   public List<NfiWidget> sectionHeaders() {
      ArrayList var1 = new ArrayList();
      Set var2 = Collections.newSetFromMap(new IdentityHashMap());
      this.sections.forEach(var2x -> collectHeaders(var2x, var1, var2));
      return var1;
   }

   public void finalizeLayout() {
      this.reflow();
      this.refreshVisibility();
   }

   private static void collectHeaders(NfiConfigSection var0, List<NfiWidget> var1, Set<NfiWidget> var2) {
      if (var2.add(var0.header())) {
         var1.add(var0.header());
      }

      if (var0.trailingWidget() != null && var2.add(var0.trailingWidget())) {
         var1.add(var0.trailingWidget());
      }

      var0.childSections().forEach(var2x -> collectHeaders(var2x, var1, var2));
   }

   public void hideAllSectionWidgets() {
      for (NfiConfigRow var2 : this.rows) {
         for (NfiWidget var4 : var2.widgets()) {
            var4.visible = false;
         }
      }

      this.sections.forEach(NfiConfigPanel::hideSectionHeaders);
   }

   public String diagnosticSnapshot() {
      long var1 = this.sectionHeaders().stream().filter(var0 -> var0.visible).count();
      long var3 = this.rows.stream().flatMap(var0 -> var0.widgets().stream()).filter(var0 -> var0.visible).count();
      List var5 = this.layoutEntries()
         .stream()
         .filter(NfiConfigLayout.Entry::visible)
         .map(
            var0 -> (var0.node() instanceof NfiConfigSection ? "S:" + ((NfiConfigSection)var0.node()).stableKey() : "R") + "@" + var0.y() + ":" + var0.height()
         )
         .collect(Collectors.toList());
      return "panel=" + System.identityHashCode(this) + " headers=" + var1 + " rows=" + var3 + " entries=" + var5;
   }

   public int controlWidth() {
      return this.width - this.labelWidth - 6 - 8;
   }

   public void setPosition(int var1, int var2) {
      this.group.setPosition(var1, var2);
   }

   public void setViewportHeight(int var1) {
      this.viewportHeight = Math.max(1, var1);
      this.scrollOffset = Math.min(this.scrollOffset, this.maxScroll());
      this.applyScroll();
   }

   public boolean mouseScrolled(double var1, double var3, double var5) {
      if (!this.rows.isEmpty()
         && !(var1 < this.group.x())
         && !(var1 >= this.group.x() + this.width)
         && !(var3 < this.baseY)
         && (this.viewportHeight == Integer.MAX_VALUE || !(var3 >= this.baseY + this.viewportHeight))
         && this.maxScroll() != 0) {
         this.scrollOffset = Compat.clamp(this.scrollOffset + (var5 < 0.0 ? 24 : -24), 0, this.maxScroll());
         this.applyScroll();
         return true;
      } else {
         return false;
      }
   }

   public void restoreScroll(int var1) {
      this.scrollOffset = Compat.clamp(var1, 0, this.maxScroll());
      this.applyScroll();
   }

   public void hoverLabel(NfiGraphics var1, int var2, int var3) {
      if (var2 >= this.baseX && var2 < this.baseX + this.labelWidth && var3 >= this.baseY && var3 < this.baseY + this.viewportHeight) {
         for (NfiConfigLayout.Entry var5 : this.layoutEntries()) {
            if (var5.visible() && var5.node() instanceof NfiConfigRowNode && var3 >= var5.y() && var3 < var5.y() + 24) {
               for (NfiWidget var7 : ((NfiConfigRowNode)var5.node()).row().widgets()) {
                  String var8 = var7.visible ? var7.tooltip() : null;
                  if (var8 != null) {
                     var1.tooltip(var8);
                     return;
                  }
               }
            }
         }
      }
   }

   public int scrollOffset() {
      return this.scrollOffset;
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 != 0) {
         return false;
      } else {
         for (NfiConfigLayout.Entry var7 : this.layoutEntries()) {
            if (var7.node() instanceof NfiConfigSection && var7.visible()) {
               NfiConfigSection var8 = (NfiConfigSection)var7.node();
               int var9 = this.baseX + var8.depth() * 12;
               int var10 = var9 + var8.header().getWidth();
               if (var1 >= var9 && var1 < var10 && var3 >= var7.y() && var3 < var7.y() + var8.headerHeight()) {
                  var8.setExpanded(!var8.expanded());
                  return true;
               }

               if (var8.trailingWidget() != null) {
                  NfiWidget var11 = var8.trailingWidget();
                  if (var1 >= var11.getX() && var1 < var11.getX() + var11.getWidth() && var3 >= var11.getY() && var3 < var11.getY() + var11.getHeight()) {
                     var11.mouseClicked(var1, var3, var5);
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public void renderLabels(NfiGraphics var1, FontRenderer var2, int var3) {
      if (this.viewportHeight == Integer.MAX_VALUE) {
         this.renderAllLabels(var1, var2, var3);
      } else {
         var1.enableScissor(this.group.x(), this.baseY, this.group.x() + this.width, this.baseY + this.viewportHeight);
         this.renderAllLabels(var1, var2, var3);
         this.renderScrollbar(var1);
         var1.disableScissor();
      }
   }

   private int maxScroll() {
      int var1 = this.rootNodes.stream().mapToInt(NfiConfigNode::contentHeight).sum();
      int var2 = var1 - this.viewportHeight;
      return var2 <= 0 ? 0 : (var2 + 24 - 1) / 24 * 24;
   }

   private void renderAllLabels(NfiGraphics var1, FontRenderer var2, int var3) {
      for (NfiConfigLayout.Entry var5 : this.layoutEntries()) {
         if (var5.visible() && var5.node() instanceof NfiConfigRowNode) {
            NfiConfigRowNode var6 = (NfiConfigRowNode)var5.node();
            var6.row().renderLabel(var1, var2, this.group.x() + var6.depth() * 12, var5.y(), var3);
         }
      }
   }

   private void applyScroll() {
      this.group.setPosition(this.baseX, this.baseY - this.scrollOffset);
      this.reflow();
      this.refreshVisibility();
   }

   private void refreshLayout() {
      this.scrollOffset = Math.min(this.scrollOffset, this.maxScroll());
      this.reflow();
      this.refreshVisibility();
   }

   private void reflow() {
      this.group.clear();
      this.group.setPosition(this.baseX, this.baseY - this.scrollOffset);

      for (NfiConfigLayout.Entry var2 : this.layoutEntries()) {
         if (var2.node() instanceof NfiConfigSection) {
            NfiConfigSection var3 = (NfiConfigSection)var2.node();
            var3.header().setWidth(Math.max(1, this.width - 4 - var2.node().depth() * 12 - (var3.trailingWidget() == null ? 0 : 28)));
            var3.setPosition(this.baseX + var2.node().depth() * 12, var2.y());
            if (var3.trailingWidget() != null) {
               var3.trailingWidget().setPosition(this.baseX + this.width - 26, var2.y() + 2);
            }
         } else if (var2.node() instanceof NfiConfigRowNode) {
            NfiConfigRowNode var5 = (NfiConfigRowNode)var2.node();
            var5.row().fitIndentedWidth(this.controlWidth(), var5.depth());
            int var4 = this.leftAlignedRows.contains(var5.row()) ? this.baseX : this.baseX + this.labelWidth + 6 + var5.depth() * 12;
            this.group.addAbsolute(var5.row().controls(), var4, var2.y() + 2);
            var5.row().compactWidgets(var4, var2.y() + 2);
         }
      }
   }

   private void refreshVisibility() {
      this.rows.forEach(var0 -> var0.widgets().forEach(var0x -> var0x.visible = false));
      this.rootNodes.forEach(var0 -> hideSectionHeaders(var0));

      for (NfiConfigLayout.Entry var2 : this.layoutEntries()) {
         if (var2.node() instanceof NfiConfigSection) {
            NfiConfigSection var3 = (NfiConfigSection)var2.node();
            boolean var4 = var2.visible();
            var3.header().visible = var4;
            if (var3.trailingWidget() != null) {
               var3.trailingWidget().visible = var4;
            }
         } else if (var2.node() instanceof NfiConfigRowNode) {
            NfiConfigRowNode var5 = (NfiConfigRowNode)var2.node();
            var5.row().widgets().forEach(var1 -> var1.visible = var2.visible());
         }
      }
   }

   private static void hideSectionHeaders(NfiConfigNode var0) {
      if (var0 instanceof NfiConfigSection) {
         NfiConfigSection var1 = (NfiConfigSection)var0;
         var1.header().visible = false;
         if (var1.trailingWidget() != null) {
            var1.trailingWidget().visible = false;
         }

         var1.childSections().forEach(NfiConfigPanel::hideSectionHeaders);
      }
   }

   private List<NfiConfigLayout.Entry> layoutEntries() {
      return NfiConfigLayout.layout(this.rootNodes, this.baseY, this.baseY + this.viewportHeight, this.scrollOffset);
   }

   private void renderScrollbar(NfiGraphics var1) {
      int var2 = this.maxScroll();
      if (var2 != 0) {
         int var3 = this.group.x() + this.width - 3;
         var1.fill(var3, this.baseY, var3 + 2, this.baseY + this.viewportHeight, NfiUiRenderer.scrollbarTrackColor());
         int var4 = this.maxScroll() + this.viewportHeight;
         int var5 = Math.max(12, this.viewportHeight * this.viewportHeight / var4);
         int var6 = this.viewportHeight - var5;
         int var7 = this.baseY + (int)Math.round((double)this.scrollOffset / var2 * var6);
         var1.fill(var3, var7, var3 + 2, var7 + var5, NfiUiRenderer.scrollbarColor());
      }
   }
}
