package com.filmoa.ui.detail;

import com.filmoa.model.Viewing;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.ToIntFunction;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * S03 왼쪽 관람 기록 카드(JList + 커스텀 ListCellRenderer).
 * 날짜 13 Bold · N차 / 플랫폼 · 별점. 선택하면 #FBEDE7 바탕 + 앰버 테두리, 아니면 #E5E5EA 테두리. 카드 사이 8.
 */
class ViewingCellRenderer implements ListCellRenderer<Viewing> {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private final ToIntFunction<Viewing> ordinalOf;

    private final JPanel cell = new JPanel(new BorderLayout());
    private final RoundedPanel card = new RoundedPanel(null, 10, BG_WINDOW);
    private final JLabel date = label(FilmoaFonts.bodyStrong(), TEXT_PRIMARY);
    private final JLabel ordinal = label(FilmoaFonts.captionSmall(), TEXT_SECONDARY);
    private final JLabel platform = label(FilmoaFonts.caption(), TEXT_SECONDARY);
    private final JLabel rating = new JLabel();

    ViewingCellRenderer(ToIntFunction<Viewing> ordinalOf) {
        this.ordinalOf = ordinalOf;
        cell.setOpaque(false);
        cell.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        card.add(row(date, ordinal));
        card.add(Box.createVerticalStrut(4));
        card.add(row(platform, rating));
        cell.add(card);
    }

    private static JLabel label(java.awt.Font font, java.awt.Color color) {
        JLabel label = new JLabel();
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private static JPanel row(JLabel left, JLabel right) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Viewing> list, Viewing viewing, int index,
                                                  boolean selected, boolean focused) {
        date.setText(viewing.watchedOn().format(DATE));
        ordinal.setText(ordinalOf.applyAsInt(viewing) + "차");
        platform.setText(viewing.platform().label());
        if (viewing.hasRating()) {
            rating.setIcon(FilmoaIcons.star(12));
            rating.setIconTextGap(3);
            rating.setText(String.format(Locale.ROOT, "%.1f", viewing.rating()));
            rating.setFont(FilmoaFonts.rowLabel());
            rating.setForeground(TEXT_PRIMARY);
        } else {
            rating.setIcon(null);
            rating.setText("별점 없음");
            rating.setFont(FilmoaFonts.caption());
            rating.setForeground(TEXT_SECONDARY);
        }
        card.setBackground(selected ? BG_ACCENT_SUBTLE : BG_WINDOW);
        card.setBorderColor(selected ? BORDER_ACCENT : BORDER_SUBTLE);
        return cell;
    }
}
