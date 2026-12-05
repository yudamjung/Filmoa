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
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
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
    /** 화면 픽셀 크기로 미리 줄이고 모서리까지 깎아 둔 포스터. 스크롤할 때마다 원본을 다시 줄이면 느리다. */
    private BufferedImage scaled;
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
                    scaled = null;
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
            Shape unclipped = g2.getClip();
            if (selected) {
                // 포스터 가장자리를 링 밑에 숨긴다. 같은 외곽선에 겹쳐 그리면 모서리·가장자리로 포스터가 비어져 나온다.
                g2.clip(inset(w, h, 1));
            }

            if (!movie.hasPoster()) {
                paintNoPoster(g2, w, h);
            } else {
                if (image != null) {
                    drawScaled(g2, w, h);
                } else {
                    g2.setColor(placeholder);
                    g2.fill(shape);
                    if (style != Style.THUMB) {
                        paintTitle(g2, w, h);
                    }
                }
            }

            if (selected) {
                g2.setClip(unclipped);
                Area ring = new Area(shape);
                ring.subtract(new Area(inset(w, h, 2)));
                g2.setColor(BORDER_ACCENT);
                g2.fill(ring);
            }
        } finally {
            g2.dispose();
        }
    }

    /** 칸 외곽선에서 d만큼 안쪽으로 들어온, 모서리가 같은 중심을 갖는 둥근 사각형. */
    private Shape inset(int w, int h, int d) {
        return new RoundRectangle2D.Float(d, d, w - 2 * d, h - 2 * d, arc - 2 * d, arc - 2 * d);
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

    /**
     * 미리 줄여 둔 포스터를 1:1 픽셀로 그린다. HiDPI(2배)에서도 선명하도록 화면 배율만큼 크게 만들어 둔다.
     * 칸 크기나 배율이 바뀔 때만 다시 만든다.
     */
    private void drawScaled(Graphics2D g2, int w, int h) {
        AffineTransform tx = g2.getTransform();
        int pw = (int) Math.ceil(w * tx.getScaleX());
        int ph = (int) Math.ceil(h * tx.getScaleY());
        if (pw <= 0 || ph <= 0) {
            return;
        }
        if (scaled == null || scaled.getWidth() != pw || scaled.getHeight() != ph) {
            scaled = renderCover(image, pw, ph, arc * tx.getScaleX());
        }
        if (tx.getType() == AffineTransform.TYPE_TRANSLATION || tx.isIdentity()) {
            g2.drawImage(scaled, 0, 0, null);
            return;
        }
        // 배율을 떼고 화면 픽셀 좌표에 그대로 찍는다(다시 늘이거나 줄이지 않음)
        g2.setTransform(new AffineTransform(1, 0, 0, 1, tx.getTranslateX(), tx.getTranslateY()));
        g2.drawImage(scaled, 0, 0, null);
        g2.setTransform(tx);
    }

    /** 칸을 꽉 채우도록(cover) 가운데를 기준으로 잘라 줄이고, 둥근 모서리 밖은 투명하게 만든다. */
    static BufferedImage renderCover(BufferedImage source, int w, int h, double arc) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
            g.setComposite(AlphaComposite.SrcIn);
            double scale = Math.max((double) w / source.getWidth(), (double) h / source.getHeight());
            int sw = (int) Math.ceil(source.getWidth() * scale);
            int sh = (int) Math.ceil(source.getHeight() * scale);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(source, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
        } finally {
            g.dispose();
        }
        return out;
    }
}
