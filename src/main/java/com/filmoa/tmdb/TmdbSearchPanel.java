package com.filmoa.tmdb;

import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.component.TextBlock;
import com.filmoa.ui.theme.FilmoaColors;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.StyleConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import static com.filmoa.ui.theme.FilmoaColors.*;

/**
 * S02 영화 정보 위쪽의 TMDB 검색. 입력을 잠깐 멈추거나 Enter·[검색]을 누르면 SwingWorker로 찾고,
 * 결과는 검색창 바로 아래 JPopupMenu(JList)에 보인다. 상태 안내는 Figma 'S02 TMDB 검색 상태'를 따른다.
 */
public class TmdbSearchPanel extends JPanel {

    /** 검색을 해 주는 쪽. 앱에서는 TmdbClient, 테스트에서는 가짜 목록. 백그라운드 스레드에서 부른다. */
    @FunctionalInterface
    public interface Source {
        List<TmdbMovie> search(String query) throws Exception;
    }

    private static final int AUTO_SEARCH_DELAY_MS = 500;
    private static final int AUTO_SEARCH_MIN_LENGTH = 2;
    private static final int VISIBLE_ROWS = 5;
    private static final int ROW_HEIGHT = 58;

    private static Source defaultSource;

    private final Source source;
    private final JTextField field = new JTextField();
    private final FilmoaButton button = new FilmoaButton("검색", FilmoaButton.Kind.SECONDARY);
    private final JPanel status = new JPanel(new BorderLayout());
    private final DefaultListModel<TmdbMovie> results = new DefaultListModel<>();
    private final JList<TmdbMovie> list = new JList<>(results);
    private final JPopupMenu popup = new JPopupMenu();
    private final JScrollPane scroll = new JScrollPane(list);
    private final Timer autoSearch = new Timer(AUTO_SEARCH_DELAY_MS, e -> search());
    private Consumer<TmdbMovie> listener = movie -> { };
    private int generation;
    private boolean choosing;

    /** App이 시작할 때 한 번 정한다. TMDB 키가 없으면 null로 두고, 그때는 검색 칸을 만들지 않는다. */
    public static void setDefaultSource(Source source) {
        defaultSource = source;
    }

    public static Source defaultSource() {
        return defaultSource;
    }

    public TmdbSearchPanel(Source source) {
        this.source = source;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        field.setFont(FilmoaFonts.body());
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "TMDB에서 영화 제목 검색");
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, FilmoaIcons.search());
        field.putClientProperty(FlatClientProperties.STYLE, "arc:8; placeholderForeground:" + hex(TEXT_PLACEHOLDER));
        field.setPreferredSize(new Dimension(100, 32));
        button.addActionListener(e -> search());
        field.addActionListener(e -> {
            if (popup.isVisible() && list.getSelectedValue() != null) {
                choose(list.getSelectedValue());
            } else {
                search();
            }
        });
        autoSearch.setRepeats(false);
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                typed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                typed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!popup.isVisible()) {
                    return;
                }
                int step = e.getKeyCode() == KeyEvent.VK_DOWN ? 1 : e.getKeyCode() == KeyEvent.VK_UP ? -1 : 0;
                if (step != 0) {
                    int next = Math.max(0, Math.min(results.size() - 1, list.getSelectedIndex() + step));
                    list.setSelectedIndex(next);
                    list.ensureIndexIsVisible(next);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    popup.setVisible(false);
                    e.consume();
                }
            }
        });

        // Tab·클릭으로 검색 칸을 떠나면 결과 창을 닫는다. 열어 두면 아래 제목·연도 칸을 가려
        // 그 칸을 누른 클릭이 결과 선택으로 들어가고, 방향키도 결과 창이 가져간다.
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!e.isTemporary()) {
                    popup.setVisible(false);
                }
            }
        });

        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.add(field, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        status.setOpaque(false);
        status.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        status.setAlignmentX(LEFT_ALIGNMENT);
        status.setVisible(false);
        add(row);
        add(status);

        buildPopup();
    }

    /** 결과를 고르면 EDT에서 부른다. */
    public void onSelect(Consumer<TmdbMovie> listener) {
        this.listener = listener;
    }

    private void typed() {
        if (choosing) {
            return;
        }
        generation++; // 입력이 바뀌면 진행 중인 검색 결과는 버린다
        popup.setVisible(false);
        showStatus(null);
        if (field.getText().strip().length() >= AUTO_SEARCH_MIN_LENGTH) {
            autoSearch.restart();
        } else {
            autoSearch.stop();
        }
    }

    private void search() {
        autoSearch.stop();
        String query = field.getText().strip();
        if (query.isEmpty()) {
            return;
        }
        int request = ++generation;
        popup.setVisible(false);
        showStatus(banner(BG_SUBTLE, new Spinner(), "TMDB에서 찾는 중이에요…", TEXT_SECONDARY, null));
        new SwingWorker<List<TmdbMovie>, Void>() {
            @Override
            protected List<TmdbMovie> doInBackground() throws Exception {
                return source.search(query);
            }

            @Override
            protected void done() {
                if (request != generation) {
                    return;
                }
                try {
                    showResults(query, get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    System.err.println("[Filmoa] TMDB 검색 실패: " + e.getCause().getMessage());
                    FilmoaButton retry = new FilmoaButton("다시 시도", FilmoaButton.Kind.SECONDARY,
                            FilmoaButton.Size.SMALL, FilmoaIcons.refresh(), null);
                    retry.addActionListener(a -> search());
                    showStatus(banner(BG_DANGER_SUBTLE, new JLabel(FilmoaIcons.wifiOff()),
                            "검색할 수 없어요. 인터넷 연결을 확인하거나, 아래 칸에 직접 입력해 주세요.", TEXT_DANGER, retry));
                }
            }
        }.execute();
    }

    private void showResults(String query, List<TmdbMovie> found) {
        results.clear();
        if (found.isEmpty()) {
            showStatus(banner(BG_SUBTLE, null,
                    "‘" + query + "’에 맞는 영화를 찾지 못했어요. 제목을 바꿔 검색하거나 직접 입력해 주세요.", TEXT_SECONDARY, null));
            return;
        }
        showStatus(null);
        found.forEach(results::addElement);
        list.setSelectedIndex(0);
        list.ensureIndexIsVisible(0);
        scroll.setPreferredSize(new Dimension(Math.max(field.getWidth() + button.getWidth() + 6, 380) - 12,
                Math.min(found.size(), VISIBLE_ROWS) * ROW_HEIGHT + 2));
        // 결과가 오기 전에 다른 칸으로 옮겨 갔으면 결과 창을 띄우지 않는다(검색 칸에 돌아와 Enter로 다시 볼 수 있다)
        if (field.isShowing() && !focusMovedAway()) {
            popup.pack();
            popup.show(field, 0, field.getHeight() + 4);
            field.requestFocusInWindow();
        }
    }

    /** 사용자가 검색 칸·[검색] 말고 다른 칸으로 옮겨 갔는지. */
    private boolean focusMovedAway() {
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        return owner != null && owner != field && owner != button;
    }

    private void choose(TmdbMovie movie) {
        popup.setVisible(false);
        autoSearch.stop();
        generation++;
        choosing = true;
        try {
            field.setText(movie.title());
        } finally {
            choosing = false;
        }
        showStatus(banner(BG_ACCENT_SUBTLE, new JLabel(FilmoaIcons.infoAccent()),
                "TMDB에서 자동 입력했어요. 아래 값은 직접 고칠 수 있어요.", TEXT_ACCENT_STRONG, null));
        listener.accept(movie);
    }

    /** 고른 영화의 포스터를 받지 못했을 때의 안내. */
    public void showPosterFailed() {
        showStatus(banner(BG_WARNING_SUBTLE, new JLabel(FilmoaIcons.imageWarning()),
                "포스터를 받지 못했어요. 포스터 없이 저장되며, 파일을 직접 골라도 돼요.", TEXT_WARNING, null));
    }

    private void showStatus(JComponent content) {
        status.removeAll();
        if (content != null) {
            status.add(content);
        }
        status.setVisible(content != null);
        revalidate();
        repaint();
    }

    private static JComponent banner(Color background, JComponent icon, String message, Color text, JComponent action) {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(8, 0), 8, background);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        if (icon != null) {
            panel.add(icon, BorderLayout.WEST);
        }
        TextBlock body = new TextBlock(message, FilmoaFonts.caption(), text, 1.25f, StyleConstants.ALIGN_LEFT);
        body.preferredSizeForWidth(action == null ? 340 : 240);
        panel.add(body, BorderLayout.CENTER);
        if (action != null) {
            JPanel holder = new JPanel(new java.awt.GridBagLayout());
            holder.setOpaque(false);
            holder.add(action);
            panel.add(holder, BorderLayout.EAST);
        }
        return panel;
    }

    private void buildPopup() {
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(ROW_HEIGHT);
        list.setFocusable(false);
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        list.setCellRenderer(new ResultRenderer());
        list.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0) {
                    list.setSelectedIndex(index);
                }
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0 && list.getCellBounds(index, index).contains(e.getPoint())) {
                    choose(results.get(index));
                }
            }
        });
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        JLabel hint = new JLabel("결과를 고르면 제목 · 개봉연도 · 장르 · 포스터가 채워져요");
        hint.setFont(FilmoaFonts.captionSmall());
        hint.setForeground(TEXT_SECONDARY);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 2, 8));
        popup.setLayout(new BorderLayout());
        popup.setFocusable(false); // 결과를 보면서 계속 입력할 수 있게
        popup.setBackground(BG_WINDOW);
        popup.add(scroll, BorderLayout.CENTER);
        popup.add(hint, BorderLayout.SOUTH);
    }

    @Override
    public void removeNotify() {
        autoSearch.stop();
        generation++;
        popup.setVisible(false);
        super.removeNotify();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    /** 결과 한 줄: 포스터 30×44 + 제목 (연도) / 장르. */
    private final class ResultRenderer extends JComponent implements ListCellRenderer<TmdbMovie> {
        private TmdbMovie movie;
        private boolean selected;

        @Override
        public Component getListCellRendererComponent(JList<? extends TmdbMovie> owner, TmdbMovie value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            movie = value;
            selected = isSelected;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                if (selected) {
                    g2.setColor(BG_ACCENT_SUBTLE);
                    g2.fill(new RoundRectangle2D.Float(0, 1, getWidth(), getHeight() - 2, 14, 14));
                }
                paintPoster(g2, 8, (getHeight() - 44) / 2);
                int x = 48;
                g2.setFont(FilmoaFonts.bodyStrong());
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(movie.title(), x, 26);
                if (movie.releaseYear() != null) {
                    int after = x + g2.getFontMetrics().stringWidth(movie.title()) + 4;
                    g2.setFont(FilmoaFonts.body());
                    g2.setColor(TEXT_SECONDARY);
                    g2.drawString("(" + movie.releaseYear() + ")", after, 26);
                }
                g2.setFont(FilmoaFonts.captionSmall());
                g2.setColor(TEXT_SECONDARY);
                g2.drawString(String.join(" · ", TmdbGenres.names(movie.genreIds())), x, 43);
            } finally {
                g2.dispose();
            }
        }

        private void paintPoster(Graphics2D g2, int x, int y) {
            BufferedImage image = PosterLoader.get().cached(movie.posterPath());
            if (image != null) {
                g2.drawImage(image, x, y, 30, 44, null);
                return;
            }
            RoundRectangle2D box = new RoundRectangle2D.Float(x, y, 30, 44, 8, 8);
            g2.setColor(BG_TITLEBAR);
            g2.fill(box);
            if (movie.hasPoster()) {
                PosterLoader.get().load(movie.posterPath(), loaded -> list.repaint(), () -> { });
            } else {
                g2.setColor(BORDER_DASHED);
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{3f, 2f}, 0f));
                g2.draw(box);
                Icon film = FilmoaIcons.film();
                film.paintIcon(this, g2, x + (30 - film.getIconWidth()) / 2, y + (44 - film.getIconHeight()) / 2);
            }
        }
    }

    /** '찾는 중' 안내의 앰버 고리. */
    private static final class Spinner extends JLabel {
        Spinner() {
            setPreferredSize(new Dimension(14, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FilmoaColors.BG_ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(1, (getHeight() - 12) / 2, 12, 12);
            g2.dispose();
        }
    }
}
