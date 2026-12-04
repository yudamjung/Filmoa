package com.filmoa.ui.component;

import com.filmoa.model.Movie;
import com.filmoa.tmdb.PosterLoader;
import com.filmoa.ui.theme.FilmoaColors;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import static com.filmoa.ui.theme.FilmoaColors.BG_TITLEBAR;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DASHED;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_LABEL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_TERTIARY;

/**
 * 카드의 포스터 칸(2:3, 모서리 8).
 * - 포스터 있음: TMDB 이미지를 꽉 채워 그린다. 받는 중이거나 실패하면 자리 색 + 제목.
 * - 포스터 없음: 점선 테두리 + 필름 아이콘 + '포스터 없음'.
 * - 선택됨: 앰버 링 2px.
 * 크기 종류: CARD(메인 카드), DETAIL(S03 84×122, 포스터 없음일 때 제목도 표시), THUMB(S04 베스트 26×34, 글자 없음).
 */
public class PosterView extends JComponent {

    public enum Style { CARD, DETAIL, THUMB, FORM }

    private final Movie movie;
    private final Style style;
    private final int arc;
    private final Color placeholder;
    private final Icon filmIcon = FilmoaIcons.film();
    private BufferedImage image;
    private boolean selected;

    public PosterView(Movie movie) {
        this(movie, Style.CARD);
    }

    public PosterView(Movie movie, Style style) {
        this.movie = movie;
        this.style = style;
        this.arc = style == Style.THUMB ? 8 : 16;
        if (style == Style.DETAIL) {
            fixSize(new Dimension(84, 122));
        } else if (style == Style.THUMB) {
            fixSize(new Dimension(26, 34));
        } else if (style == Style.FORM) {
            fixSize(new Dimension(96, 140));
        }
        this.placeholder = FilmoaColors.POSTER_PLACEHOLDERS[
                Math.floorMod(movie.title().hashCode(), FilmoaColors.POSTER_PLACEHOLDERS.length)];
        if (movie.hasPoster()) {
            image = PosterLoader.get().cached(movie.posterPath());
            if (image == null) {
                PosterLoader.get().load(movie.posterPath(), loaded -> {
                    image = loaded;
                    repaint();
                }, () -> { /* 실패하면 자리 색 그대로. 경고 안내는 상세 화면(S03)에서 보여 준다. */ });
            }
        }
    }

    private void fixSize(Dimension size) {
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
    }

    void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);

            if (!movie.hasPoster()) {
                paintNoPoster(g2, w, h);
            } else {
                g2.setColor(placeholder);
                g2.fill(shape);
                if (image != null) {
                    Shape oldClip = g2.getClip();
                    g2.clip(shape);
                    drawCover(g2, w, h);
                    g2.setClip(oldClip);
                } else if (style != Style.THUMB) {
                    paintTitle(g2, w, h);
                }
            }

            if (selected) {
                g2.setColor(BORDER_ACCENT);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc + 2, arc + 2));
            }
        } finally {
            g2.dispose();
        }
    }

    private void paintNoPoster(Graphics2D g2, int w, int h) {
        g2.setColor(BG_TITLEBAR);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        g2.setColor(BORDER_DASHED);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f, new float[]{4f, 3f}, 0f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, arc, arc));
        if (style == Style.THUMB) {
            return;
        }

        FontMetrics micro = g2.getFontMetrics(FilmoaFonts.micro());
        FontMetrics titleFm = g2.getFontMetrics(FilmoaFonts.captionSmallStrong());
        String text = "포스터 없음";
        boolean withTitle = style == Style.DETAIL;
        int blockHeight = filmIcon.getIconHeight() + 6 + micro.getHeight() + (withTitle ? titleFm.getHeight() + 2 : 0);
        int y = (h - blockHeight) / 2;
        filmIcon.paintIcon(this, g2, (w - filmIcon.getIconWidth()) / 2, y);
        y += filmIcon.getIconHeight() + 6;
        if (withTitle) {
            String title = ellipsize(movie.title(), titleFm, w - 12);
            g2.setFont(FilmoaFonts.captionSmallStrong());
            g2.setColor(TEXT_LABEL);
            g2.drawString(title, (w - titleFm.stringWidth(title)) / 2, y + titleFm.getAscent());
            y += titleFm.getHeight() + 2;
        }
        g2.setFont(FilmoaFonts.micro());
        g2.setColor(TEXT_TERTIARY);
        g2.drawString(text, (w - micro.stringWidth(text)) / 2, y + micro.getAscent());
    }

    private void paintTitle(Graphics2D g2, int w, int h) {
        g2.setFont(FilmoaFonts.captionSmallStrong());
        FontMetrics fm = g2.getFontMetrics();
        String title = ellipsize(movie.title(), fm, w - 16);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.92f));
        g2.setColor(TEXT_ON_DARK);
        g2.drawString(title, 8, h - 8 - fm.getDescent());
        g2.setComposite(AlphaComposite.SrcOver);
    }

    private static String ellipsize(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "…";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }

    /** 칸을 꽉 채우도록(cover) 가운데를 기준으로 잘라 그린다. HiDPI에서도 선명하도록 원본에서 바로 그린다. */
    private void drawCover(Graphics2D g2, int w, int h) {
        double scale = Math.max((double) w / image.getWidth(), (double) h / image.getHeight());
        int sw = (int) Math.ceil(image.getWidth() * scale);
        int sh = (int) Math.ceil(image.getHeight() * scale);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(image, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
    }
}
