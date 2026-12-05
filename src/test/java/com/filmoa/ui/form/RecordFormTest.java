package com.filmoa.ui.form;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.TestMovies;
import com.filmoa.model.Movie;
import com.filmoa.model.Platform;
import com.filmoa.tmdb.TmdbMovie;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.DialogDriver;
import com.filmoa.ui.DialogDriver.Step;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatLightLaf;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class RecordFormTest {

    private final SampleMovieRepository repo = TestMovies.repository();

    @BeforeEach
    void lookAndFeel() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            FilmoaFonts.load();
            FlatLightLaf.setup();
        });
    }

    @AfterEach
    void noTmdb() {
        TmdbSearchPanel.setDefaultSource(null);
    }

    @Test
    @SuppressWarnings("unchecked")
    void platformsAreShownInKorean() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JComboBox<Platform> combo = (JComboBox<Platform>) DialogDriver
                    .all(new ViewingFieldsPanel("첫 관람"), JComboBox.class).getFirst();
            ListCellRenderer<Object> renderer = (ListCellRenderer<Object>) (ListCellRenderer<?>) combo.getRenderer();
            List<String> shown = new ArrayList<>();
            for (int i = 0; i < combo.getItemCount(); i++) {
                Component c = renderer.getListCellRendererComponent(new JList<>(), combo.getItemAt(i), i, false, false);
                shown.add(((JLabel) c).getText());
            }
            assertEquals(List.of("플랫폼 선택", "넷플릭스", "디즈니+", "애플TV+", "티빙", "쿠팡플레이",
                    "웨이브", "왓챠", "극장", "TV", "기타"), shown);
        });
    }

    @Test
    void choosingTmdbResultFillsTheFormAndSaves() throws Exception {
        TmdbSearchPanel.setDefaultSource(query ->
                List.of(new TmdbMovie(496243, "기생충", 2019, null, List.of(35, 53, 18))));
        AddRecordDialog[] dialog = new AddRecordDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            dialog[0] = new AddRecordDialog(null, repo);
            dialog[0].setModal(false);
            dialog[0].setVisible(true);
            JTextField search = DialogDriver.all(dialog[0].getContentPane(), JTextField.class).getFirst();
            search.setText("기생");
            DialogDriver.button(dialog[0].getContentPane(), "검색").doClick(0);
        });
        JList<?> results = waitForResults();
        SwingUtilities.invokeAndWait(() -> {
            java.awt.Rectangle row = results.getCellBounds(0, 0);
            results.dispatchEvent(new MouseEvent(results, MouseEvent.MOUSE_RELEASED, 0, 0, row.x + 5, row.y + 5,
                    1, false, MouseEvent.BUTTON1));
            DialogDriver.all(dialog[0].getContentPane(), JComboBox.class).getFirst().setSelectedItem(Platform.THEATER);
            DialogDriver.button(dialog[0].getContentPane(), "저장").doClick(0);
            dialog[0].dispose();
        });

        Movie saved = repo.findById(dialog[0].savedMovieId()).orElseThrow();
        assertEquals("기생충", saved.title());
        assertEquals(2019, saved.releaseYear());
        assertEquals(List.of("코미디", "드라마", "스릴러"), saved.genres()); // genre 표 순서
        assertEquals(496243L, saved.tmdbId());
    }

    private static JList<?> waitForResults() throws Exception {
        for (int i = 0; i < 100; i++) {
            JList<?>[] found = new JList<?>[1];
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) {
                    for (JList<?> list : DialogDriver.all(window, JList.class)) {
                        if (list.isShowing() && list.getModel().getSize() > 0
                                && list.getModel().getElementAt(0) instanceof TmdbMovie) {
                            found[0] = list;
                        }
                    }
                }
            });
            if (found[0] != null) {
                return found[0];
            }
            Thread.sleep(30);
        }
        throw new AssertionError("TMDB 결과 목록이 뜨지 않았어요");
    }

    @Test
    void renamingToAnotherMovieIsRefused() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EditMovieDialog dialog = new EditMovieDialog(null, repo, repo.findById(1).orElseThrow());
            List<JTextField> fields = DialogDriver.all(dialog.getContentPane(), JTextField.class);
            fields.get(0).setText("파묘");
            fields.get(1).setText("2024");
            boolean warned = DialogDriver.drive(() -> DialogDriver.button(dialog.getContentPane(), "저장").doClick(0),
                    List.of(new Step(d -> "같은 영화가 이미 있어요".equals(d.getTitle()),
                            d -> DialogDriver.button(d.getContentPane(), "확인").doClick(0))));
            dialog.dispose();
            assertTrue(warned, "P3 팝업");
            assertTrue(!dialog.isSaved());
        });
        assertEquals("인셉션", repo.findById(1).orElseThrow().title());
    }

    @Test
    void genrePopupHasTheDesignWidth() throws Exception {
        SwingUtilities.invokeAndWait(() -> assertEquals(400,
                new GenrePickerPopup(GenrePickerPopup.DEFAULT_GENRES, () -> { }).getComponent(0).getPreferredSize().width));
    }

    @Test
    void genreChangesApplyOnlyAfterPressingApply() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GenrePickerPopup popup = new GenrePickerPopup(GenrePickerPopup.DEFAULT_GENRES, () -> { });
            popup.setSelectedGenres(List.of("액션"));
            JCheckBox drama = DialogDriver.all(popup, JCheckBox.class).stream()
                    .filter(b -> b.getText().equals("드라마")).findFirst().orElseThrow();
            drama.doClick(0);
            assertEquals(List.of("액션"), popup.getSelectedGenres());
            DialogDriver.button(popup, "적용").doClick(0);
            assertEquals(List.of("액션", "드라마"), popup.getSelectedGenres());
        });
    }
}
