package com.filmoa;

import com.filmoa.config.AppConfig;
import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.JdbcMovieRepository;
import com.filmoa.tmdb.TmdbClient;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.main.MainFrame;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaTheme;

import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.List;


public final class App {

    public static final String VERSION = "1.0";

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Filmoa");
        List<String> options = Arrays.asList(args);

        AppConfig config = AppConfig.load();
        System.out.println("[Filmoa] " + config);

        FilmoaTheme.Mode theme = FilmoaTheme.saved();
        FilmoaTheme.prepareNativeAppearance(theme);
        FilmoaFonts.load();
        FilmoaTheme.install(theme);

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
                repository = new SampleMovieRepository();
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
        });
    }
}
