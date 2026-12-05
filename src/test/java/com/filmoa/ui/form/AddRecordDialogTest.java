package com.filmoa.ui.form;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.TestMovies;
import com.filmoa.model.Platform;
import com.filmoa.ui.DialogDriver;
import com.filmoa.ui.DialogDriver.Step;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatLightLaf;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class AddRecordDialogTest {

    @Test
    void sameMovieCanBeAddedAsAnotherViewingFromThePopup() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SampleMovieRepository repo = TestMovies.repository();
        SwingUtilities.invokeAndWait(() -> {
            FilmoaFonts.load();
            FlatLightLaf.setup();
            AddRecordDialog dialog = new AddRecordDialog(null, repo);
            List<JTextField> fields = DialogDriver.all(dialog.getContentPane(), JTextField.class).stream()
                    .filter(JTextField::isEditable).toList();
            fields.get(0).setText("인셉션");
            fields.get(1).setText("2010");
            DialogDriver.all(dialog.getContentPane(), JComboBox.class).getFirst().setSelectedItem(Platform.WATCHA);

            boolean popupShown = DialogDriver.drive(() -> dialog.setVisible(true), List.of(
                    new Step(d -> d == dialog, d -> SwingUtilities.invokeLater(
                            () -> DialogDriver.button(dialog.getContentPane(), "저장").doClick(0))),
                    new Step(d -> DialogDriver.button(d.getContentPane(), "기존 작품에 관람 추가") != null,
                            d -> DialogDriver.button(d.getContentPane(), "기존 작품에 관람 추가").doClick(0))));
            dialog.dispose();

            assertTrue(popupShown, "중복 안내 팝업");
            assertTrue(dialog.isSaved());
            assertEquals(1, dialog.savedMovieId());
        });
        assertEquals(12, repo.findAll().size());
        assertEquals(3, repo.findViewings(1).size());
    }
}
