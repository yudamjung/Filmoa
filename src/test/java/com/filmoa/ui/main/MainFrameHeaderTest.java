package com.filmoa.ui.main;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.SearchField;
import com.filmoa.ui.component.SegmentedControl;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatLightLaf;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class MainFrameHeaderTest {

    @Test
    void headerStaysInPlaceAcrossViewsAndSearchInput() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            FilmoaFonts.load();
            FlatLightLaf.setup();
            MainFrame frame = new MainFrame(new SampleMovieRepository(true));
            try {
                frame.pack(); // 화면에 띄우지 않고 배치만 한다
                Container header = (Container) ((BorderLayout) frame.getContentPane().getLayout())
                        .getLayoutComponent(BorderLayout.NORTH);
                SearchField search = find(header, SearchField.class);
                SegmentedControl segmented = find(header, SegmentedControl.class);

                for (int width : new int[]{900, 1000, 1001, 1440}) {
                    frame.setSize(width, 650);
                    List<Rectangle> movies = bounds(frame, header);

                    search.setText("기생충");
                    assertEquals(movies, bounds(frame, header), "검색어 입력, 폭 " + width);

                    segment(segmented, 1).doClick(0);
                    assertFalse(search.isVisible());
                    assertEquals(movies, bounds(frame, header), "통계, 폭 " + width);

                    segment(segmented, 0).doClick(0);
                    search.setText("");
                    assertTrue(search.isVisible());
                    assertEquals(movies, bounds(frame, header), "내 영화 복귀, 폭 " + width);
                }
            } finally {
                frame.dispose();
            }
        });
    }

    private static List<Rectangle> bounds(MainFrame frame, Container header) {
        frame.validate();
        List<Rectangle> result = new ArrayList<>();
        result.add(header.getBounds());
        result.add(find(header, JLabel.class).getBounds()); // 로고
        result.add(find(header, SegmentedControl.class).getBounds());
        result.add(find(header, FilmoaButton.class).getBounds());
        return result;
    }

    private static AbstractButton segment(SegmentedControl segmented, int index) {
        return (AbstractButton) segmented.getComponent(index);
    }

    private static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T found = find(container, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
