package com.filmoa.ui.component;

import com.filmoa.model.Movie;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PosterViewTest {

    private static final int WIDTH = 147;
    private static final int HEIGHT = 221;
    private static final int SCALE = 2;

    @Test
    void selectedRingCoversPosterEdgeAndCorners() throws Exception {
        PosterView view = new PosterView(new Movie(1, null, "선택", 2026, List.of(), LocalDate.of(2026, 1, 1),
                null, Set.of(), 1, "local-test-image"));
        BufferedImage blue = new BufferedImage(200, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D fill = blue.createGraphics();
        fill.setColor(Color.BLUE);
        fill.fillRect(0, 0, 200, 300);
        fill.dispose();
        Field image = PosterView.class.getDeclaredField("image");
        image.setAccessible(true);
        image.set(view, blue);
        view.setSize(WIDTH, HEIGHT);
        view.setSelected(true);

        BufferedImage out = new BufferedImage(WIDTH * SCALE, HEIGHT * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.scale(SCALE, SCALE);
        view.paint(g);
        g.dispose();

        // 링 바깥 가장자리에서 1px 안쪽보다 바깥에는 포스터 색이 비치면 안 된다
        var inside = new RoundRectangle2D.Double(SCALE, SCALE, (WIDTH - 2) * SCALE, (HEIGHT - 2) * SCALE,
                14 * SCALE, 14 * SCALE);
        int leaked = 0;
        for (int y = 0; y < out.getHeight(); y++) {
            for (int x = 0; x < out.getWidth(); x++) {
                Color c = new Color(out.getRGB(x, y), true);
                if (!inside.contains(x + 0.5, y + 0.5) && c.getAlpha() > 25 && c.getBlue() > c.getRed()) {
                    leaked++;
                }
            }
        }
        assertEquals(0, leaked, "링 바깥으로 보이는 포스터 픽셀 수");
    }
}
