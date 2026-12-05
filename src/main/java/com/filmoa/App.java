package com.filmoa;

import com.filmoa.config.AppConfig;
import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.JdbcMovieRepository;
import com.filmoa.tmdb.SamplePosterResolver;
import com.filmoa.tmdb.TmdbClient;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.main.MainFrame;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.BG_INVERSE;
import static com.filmoa.ui.theme.FilmoaColors.BG_MENUBAR;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

public final class App {

    public static final String VERSION = "1.0";

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Filmoa");
        List<String> options = Arrays.asList(args);
        boolean empty = options.contains("--empty");

        AppConfig config = AppConfig.load();
        System.out.println("[Filmoa] " + config);

        FilmoaFonts.load();
        setupLookAndFeel();

        TmdbClient tmdb = config.tmdbApiKey().map(key -> new TmdbClient(key, config.tmdbLanguage())).orElse(null);
        // S02 검색 칸. 키가 없으면 검색 칸 없이 직접 입력만 한다.
        if (tmdb != null) {
            TmdbSearchPanel.setDefaultSource(query -> tmdb.searchMovies(query, null));
        }
        MovieRepository repository;
        try {
            if (options.contains("--simulate-db-error")) {
                throw new DataAccessException("simulated connection failure");
            }
            if (config.hasDatabase()) {
                repository = new JdbcMovieRepository(
                        config.dbUrl().orElseThrow(),
                        config.dbUser().orElseThrow(),
                        config.dbPassword().orElse("")
                );
            } else {
                repository = new SampleMovieRepository(!empty);
            }
        } catch (DataAccessException e) {
            // P9 · 앱 시작 시 DB 연결 실패 → 안내 후 종료
            SwingUtilities.invokeLater(() -> {
                Popups.dbConnectionFailed(null);
                System.exit(1);
            });
            return;
        }

        MovieRepository ready = repository;
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(ready);
            frame.setVisible(true);
            if (tmdb != null && ready instanceof SampleMovieRepository sample) {
                SamplePosterResolver.resolveInBackground(sample, tmdb, frame::reloadMovies);
            }
        });
    }

    private static void setupLookAndFeel() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#C4461A"));
        UIManager.put("defaultFont", FilmoaFonts.body());
        FlatLightLaf.setup();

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
        UIManager.put("ToolTip.foreground", TEXT_ON_DARK);
    }
}
