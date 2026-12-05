package com.filmoa.ui.detail;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.TestMovies;
import com.filmoa.model.Platform;
import com.filmoa.ui.DialogDriver;
import com.filmoa.ui.DialogDriver.Step;
import com.filmoa.ui.form.EditMovieDialog;
import com.filmoa.ui.form.ViewingDialog;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatLightLaf;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class MovieDetailDialogTest {

    private final SampleMovieRepository repo = TestMovies.repository();

    private void onDetail(Consumer<MovieDetailDialog> body) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            FilmoaFonts.load();
            FlatLightLaf.setup();
            MovieDetailDialog detail = new MovieDetailDialog(null, repo, 1);
            try {
                body.accept(detail);
            } finally {
                detail.dispose();
            }
        });
    }

    private static boolean clickAndDrive(MovieDetailDialog detail, String label, Class<? extends JDialog> type,
                                         Consumer<JDialog> operate) {
        return DialogDriver.drive(() -> DialogDriver.button(detail.getContentPane(), label).doClick(0),
                List.of(new Step(type::isInstance, operate)));
    }

    private static JTextField textField(JDialog dialog, String currentText) {
        return DialogDriver.all(dialog.getContentPane(), JTextField.class).stream()
                .filter(f -> f.isEditable() && f.getText().equals(currentText))
                .findFirst().orElseThrow();
    }

    @Test
    void addViewingButtonSavesAnotherRecordForTheSameMovie() throws Exception {
        onDetail(detail -> {
            boolean opened = clickAndDrive(detail, "관람 추가", ViewingDialog.class, dialog -> {
                DialogDriver.all(dialog.getContentPane(), JComboBox.class).getFirst().setSelectedItem(Platform.TVING);
                DialogDriver.button(dialog.getContentPane(), "저장").doClick(0);
            });

            assertTrue(opened, "관람 추가 창");
            assertEquals(3, repo.findViewings(1).size());
            assertEquals(12, repo.findAll().size());
        });
    }

    @Test
    void editViewingButtonUpdatesSelectedRecordOnly() throws Exception {
        onDetail(detail -> {
            boolean opened = clickAndDrive(detail, "관람 수정", ViewingDialog.class, dialog -> {
                textField(dialog, "두 번째라 결말보다 과정이 보였다").setText("고친 한줄평");
                DialogDriver.button(dialog.getContentPane(), "저장").doClick(0);
            });

            assertTrue(opened, "관람 수정 창");
            assertEquals("고친 한줄평", repo.findViewings(1).get(0).oneLiner());
            assertEquals(3.5, repo.findViewings(1).get(0).rating());
            assertEquals("꿈속의 꿈, 극장에서 봐야 하는 영화", repo.findViewings(1).get(1).oneLiner());
        });
    }

    @Test
    void editMovieButtonUpdatesMovieInfo() throws Exception {
        onDetail(detail -> {
            boolean opened = clickAndDrive(detail, "작품 정보 수정", EditMovieDialog.class, dialog -> {
                textField(dialog, "인셉션").setText("Inception");
                DialogDriver.button(dialog.getContentPane(), "저장").doClick(0);
            });

            assertTrue(opened, "작품 정보 수정 창");
            assertEquals("Inception", repo.findById(1).orElseThrow().title());
            assertEquals(2, repo.findViewings(1).size());
        });
    }

    @Test
    void lostConnectionShowsPopupInsteadOfOpeningDetail() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SampleMovieRepository broken = new SampleMovieRepository() {
            @Override
            public java.util.Optional<com.filmoa.model.Movie> findById(long id) {
                throw new com.filmoa.data.DataAccessException("connection lost");
            }
        };
        TestMovies.fill(broken);
        SwingUtilities.invokeAndWait(() -> {
            FilmoaFonts.load();
            FlatLightLaf.setup();
            boolean[] changed = new boolean[1];
            boolean warned = DialogDriver.drive(() -> changed[0] = MovieDetailDialog.open(null, broken, 1),
                    List.of(new Step(d -> "DB 연결이 끊겼어요".equals(d.getTitle()),
                            d -> DialogDriver.button(d.getContentPane(), "확인").doClick(0))));
            assertTrue(warned, "연결 끊김 팝업");
            assertTrue(!changed[0]);
            assertTrue(java.util.Arrays.stream(java.awt.Window.getWindows())
                    .noneMatch(w -> w instanceof MovieDetailDialog && w.isShowing()), "상세 창은 열리지 않는다");
        });
    }
}
