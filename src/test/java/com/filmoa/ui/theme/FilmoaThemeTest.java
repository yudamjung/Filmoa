package com.filmoa.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FilmoaThemeTest {

    @AfterEach
    void backToLight() throws Exception {
        SwingUtilities.invokeAndWait(() -> FilmoaTheme.install(FilmoaTheme.Mode.LIGHT));
    }

    @Test
    void switchingThemeChangesTokensAndRestylesComponents() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FilmoaTheme.install(FilmoaTheme.Mode.LIGHT);
            JTextField field = new JTextField();
            FilmoaTheme.style(field, () -> "background:" + FilmoaColors.hex(FilmoaColors.BG_WINDOW));
            assertEquals("#FFFFFF", FilmoaColors.hex(FilmoaColors.BG_WINDOW));
            assertEquals("background:#FFFFFF", field.getClientProperty(FlatClientProperties.STYLE));

            java.awt.Window window = new javax.swing.JWindow();
            window.add(field);
            try {
                FilmoaTheme.apply(FilmoaTheme.Mode.DARK);
                assertEquals(FilmoaTheme.Mode.DARK, FilmoaTheme.current());
                assertEquals("#1C1C1E", FilmoaColors.hex(FilmoaColors.BG_WINDOW));
                assertEquals("background:#1C1C1E", field.getClientProperty(FlatClientProperties.STYLE));
                assertEquals(FilmoaColors.BG_SUBTLE, UIManager.getColor("TextField.background"));

                FilmoaTheme.apply(FilmoaTheme.Mode.LIGHT);
                assertEquals("background:#FFFFFF", field.getClientProperty(FlatClientProperties.STYLE));
                assertEquals("#FFFFFF", FilmoaColors.hex(UIManager.getColor("TextField.background")));
            } finally {
                window.dispose();
            }
        });
    }
}
