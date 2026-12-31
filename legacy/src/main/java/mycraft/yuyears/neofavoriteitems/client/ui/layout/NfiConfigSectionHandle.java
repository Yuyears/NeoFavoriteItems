package mycraft.yuyears.neofavoriteitems.client.ui.layout;
import mycraft.yuyears.neofavoriteitems.Compat;

import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;


/** Explicit parent handle for building nested configuration sections. */
public final class NfiConfigSectionHandle {
    private final NfiConfigPanel panel;
    private final NfiConfigSection section;

    NfiConfigSectionHandle(NfiConfigPanel panel, NfiConfigSection section) {
        this.panel = panel;
        this.section = section;
    }

    public NfiConfigSectionHandle add(String label, NfiWidget widget) {
        panel.addToSection(section, new NfiConfigRow(label, widget));
        return this;
    }

    public NfiConfigSectionHandle add(String label, NfiWidgetGroup group,
                                      java.util.List<NfiWidget> widgets) {
        panel.addToSection(section, new NfiConfigRow(label, group, widgets));
        return this;
    }

    public NfiConfigSectionHandle child(String title, String stableKey) {
        return panel.beginHandleChild(section, title, stableKey);
    }

    public NfiConfigSection section() { return section; }
}
