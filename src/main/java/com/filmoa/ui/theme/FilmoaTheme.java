package com.filmoa.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.JComponent;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.awt.Window;
import java.util.Map;
import java.util.function.Supplier;
import java.util.prefs.Preferences;

import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.BG_INVERSE;
import static com.filmoa.ui.theme.FilmoaColors.BG_MENUBAR;
import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_INVERSE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

public final class FilmoaTheme {

    public enum Mode { LIGHT, DARK }

    private static final String PREF_KEY = "theme";
    private static final String STYLE_SUPPLIER = "filmoa.style";

    private static final Map<Integer, Integer> DARK_ICON_COLORS = Map.of(
            0x1D1D1F, 0xF5F5F7,
            0x6E6E73, 0xA1A1A6,
            0xAEAEB2, 0x6E6E73,
            0xE5E5EA, 0x48484C,
            0xC4461A, 0xF0784A,
            0xC4161C, 0xFF6B66,
            0x8A5300, 0xF5B748,
            0xB26B00, 0xF5B748);

    private FilmoaTheme() {
    }

    public static Mode current() {
        return FilmoaColors.isDark() ? Mode.DARK : Mode.LIGHT;
    }

    public static Mode saved() {
        String value = prefs().get(PREF_KEY, Mode.LIGHT.name());
        return Mode.DARK.name().equals(value) ? Mode.DARK : Mode.LIGHT;
    }

    public static void prepareNativeAppearance(Mode mode) {
        System.setProperty("apple.awt.application.appearance",
                mode == Mode.DARK ? "NSAppearanceNameDarkAqua" : "NSAppearanceNameAqua");
    }

    public static void install(Mode mode) {
        FilmoaColors.setDark(mode == Mode.DARK);
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", FilmoaColors.hex(FilmoaColors.BG_ACCENT)));
        if (mode == Mode.DARK) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        putDefaults();
        FlatSVGIcon.ColorFilter.getInstance().setMapper(FilmoaTheme::iconColor);
    }

    public static void switchTo(Mode mode) {
        prefs().put(PREF_KEY, mode.name());
        apply(mode);
    }

    public static void apply(Mode mode) {
        if (mode == current()) {
            return;
        }
        FlatAnimatedLafChange.showSnapshot();
        install(mode);
        for (Window window : Window.getWindows()) {
            restyle(window);
        }
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    public static void style(JComponent component, Supplier<String> style) {
        component.putClientProperty(STYLE_SUPPLIER, style);
        component.putClientProperty(FlatClientProperties.STYLE, style.get());
    }

    private static void restyle(Component component) {
        if (component instanceof JComponent c && c.getClientProperty(STYLE_SUPPLIER) instanceof Supplier<?> style) {
            c.putClientProperty(FlatClientProperties.STYLE, style.get());
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                restyle(child);
            }
        }
    }

    private static Color iconColor(Color color) {
        if (!FilmoaColors.isDark()) {
            return color;
        }
        Integer mapped = DARK_ICON_COLORS.get(color.getRGB() & 0xFFFFFF);
        return mapped == null ? color : new Color((color.getAlpha() << 24) | mapped, true);
    }

    private static Preferences prefs() {
        return Preferences.userNodeForPackage(FilmoaTheme.class);
    }

    private static void putDefaults() {
        UIManager.put("defaultFont", FilmoaFonts.body());
        UIManager.put("Panel.background", BG_WINDOW);
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);

        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", BG_WINDOW);

        UIManager.put("MenuBar.background", BG_MENUBAR);
        UIManager.put("MenuBar.borderColor", BORDER_SUBTLE);
        UIManager.put("MenuBar.hoverBackground", BORDER_SUBTLE);
        UIManager.put("MenuBar.selectionBackground", BORDER_SUBTLE);
        UIManager.put("MenuBar.selectionForeground", TEXT_PRIMARY);
        UIManager.put("MenuBar.selectionArc", 5);
        UIManager.put("MenuBar.itemMargins", new Insets(4, 9, 4, 9));
        UIManager.put("PopupMenu.borderCornerRadius", 10);
        UIManager.put("PopupMenu.borderColor", BORDER_DEFAULT);
        UIManager.put("PopupMenu.borderInsets", new Insets(5, 5, 5, 5));
        UIManager.put("Separator.foreground", BORDER_SUBTLE);
        for (String prefix : new String[]{"Menu", "MenuItem", "RadioButtonMenuItem", "CheckBoxMenuItem"}) {
            UIManager.put(prefix + ".selectionBackground", BG_CONTROL);
            UIManager.put(prefix + ".selectionForeground", TEXT_PRIMARY);
            UIManager.put(prefix + ".acceleratorForeground", TEXT_SECONDARY);
            UIManager.put(prefix + ".acceleratorSelectionForeground", TEXT_SECONDARY);
        }
        UIManager.put("MenuItem.selectionArc", 6);
        UIManager.put("MenuItem.margin", new Insets(5, 10, 5, 10));
        UIManager.put("MenuItem.minimumWidth", 208);

        UIManager.put("ToolTip.background", BG_INVERSE);
        UIManager.put("ToolTip.foreground", TEXT_ON_INVERSE);

        boolean dark = FilmoaColors.isDark();
        for (String key : new String[]{"TextField", "FormattedTextField", "PasswordField", "TextArea",
                "EditorPane", "TextPane", "Spinner", "ComboBox", "List", "PopupMenu"}) {
            UIManager.put(key + ".background", dark ? BG_SUBTLE : null);
        }
        for (String key : new String[]{"ComboBox.buttonBackground", "ComboBox.buttonEditableBackground",
                "ComboBox.popupBackground", "Spinner.buttonBackground"}) {
            UIManager.put(key, dark ? BG_SUBTLE : null);
        }
        UIManager.put("Component.borderColor", dark ? BORDER_DEFAULT : null);
        UIManager.put("Component.disabledBorderColor", dark ? BORDER_SUBTLE : null);
    }
}
