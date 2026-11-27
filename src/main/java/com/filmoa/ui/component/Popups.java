package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_DANGER_ICON;
import static com.filmoa.ui.theme.FilmoaColors.BG_WARNING_ICON;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * Figma 'Popup'(JOptionPane 대용 확인·안내 창 P1~P9).
 * 폭 412, 모서리 14, 아이콘 칸 38 + 제목 14 Bold + 설명 12(줄간격 160%), 버튼은 Small(26)로 오른쪽 정렬.
 * 주된 동작은 오른쪽 끝, 되돌릴 수 없는 동작은 빨간색. Esc는 취소, Enter는 오른쪽 끝 버튼.
 */
public final class Popups {

    /** 아이콘 칸 색과 아이콘. */
    public enum Kind {
        INFO(BG_ACCENT_SUBTLE), WARNING(BG_WARNING_ICON), DANGER(BG_DANGER_ICON);

        private final Color tileColor;

        Kind(Color tileColor) {
            this.tileColor = tileColor;
        }

        Icon icon() {
            return switch (this) {
                case INFO -> FilmoaIcons.logo();
                case WARNING -> FilmoaIcons.warningYellow();
                case DANGER -> FilmoaIcons.warningDanger();
            };
        }
    }

    private static final int CARD_WIDTH = 412;
    private static final int SHADOW = 16;

    private Popups() {
    }

    // ------------------------------------------------------------ 자주 쓰는 팝업

    public static void info(Component parent, String title, String message) {
        show(parent, Kind.INFO, title, message,
                new FilmoaButton("확인", FilmoaButton.Kind.PRIMARY, FilmoaButton.Size.SMALL));
    }

    /** 되돌릴 수 없는 동작 확인(P4·P5). 빨간 버튼을 누르면 true. */
    public static boolean confirmDanger(Component parent, String title, String message, String confirmLabel) {
        FilmoaButton confirm = new FilmoaButton(confirmLabel, FilmoaButton.Kind.DANGER_FILLED, FilmoaButton.Size.SMALL);
        return show(parent, Kind.DANGER, title, message, cancelButton(), confirm) == confirm;
    }

    /** 경고 후 다른 동작 제안(P6). 앰버 버튼을 누르면 true. */
    public static boolean confirmWarning(Component parent, String title, String message, String confirmLabel) {
        FilmoaButton confirm = new FilmoaButton(confirmLabel, FilmoaButton.Kind.PRIMARY, FilmoaButton.Size.SMALL);
        return show(parent, Kind.WARNING, title, message, cancelButton(), confirm) == confirm;
    }

    /** 오류 안내(버튼 하나). */
    public static void alertError(Component parent, String title, String message, String buttonLabel) {
        show(parent, Kind.DANGER, title, message,
                new FilmoaButton(buttonLabel, FilmoaButton.Kind.DANGER_FILLED, FilmoaButton.Size.SMALL));
    }

    /** P7 · F04 저장 실패. S02 저장 흐름(서진)에서 DataAccessException을 받으면 띄운다. */
    public static void saveFailed(Component parent) {
        alertError(parent, "저장하지 못했어요",
                "저장하는 중 문제가 생겨 아무것도 저장되지 않았어요. 입력한 내용은 그대로 있으니 다시 시도해 주세요.", "확인");
    }

    /** P8 · F03 삭제 실패. */
    public static void deleteFailed(Component parent) {
        alertError(parent, "삭제하지 못했어요",
                "삭제하는 중 문제가 생겼어요. 기록은 그대로 남아 있어요. 잠시 후 다시 시도해 주세요.", "확인");
    }

    /** P9 · F04 앱 시작 시 DB 연결 실패. 버튼을 누르면 호출한 쪽에서 앱을 끝낸다. */
    public static void dbConnectionFailed(Component parent) {
        alertError(parent, "DB에 연결할 수 없어요",
                "MySQL이 실행 중인지, .env의 주소·계정을 확인해 주세요. 앱을 종료합니다.", "종료");
    }

    private static FilmoaButton cancelButton() {
        return new FilmoaButton("취소", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
    }

    // ------------------------------------------------------------ 본체

    /** 팝업을 띄우고 누른 버튼을 돌려준다. Esc나 창 닫기는 null. */
    public static FilmoaButton show(Component parent, Kind kind, String title, String message, FilmoaButton... buttons) {
        Window owner = parent == null ? null
                : parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        FilmoaButton[] result = new FilmoaButton[1];

        boolean translucent = supportsTranslucency();
        dialog.setUndecorated(true);
        if (translucent) {
            dialog.setBackground(new Color(0, 0, 0, 0));
            // macOS가 투명 여백까지 포함한 사각형 그림자를 따로 그리지 않게 끈다(그림자는 ShadowPanel이 그림).
            dialog.getRootPane().putClientProperty("Window.shadow", Boolean.FALSE);
        }

        JComponent card = buildCard(kind, title, message, buttons);
        for (FilmoaButton button : buttons) {
            button.addActionListener(e -> {
                result[0] = button;
                dialog.dispose();
            });
        }

        JPanel root = translucent ? new ShadowPanel(card) : wrapOpaque(card);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(buttons[buttons.length - 1]);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }

    /** 미리 보기·테스트용: 화면에 띄우지 않고 팝업 카드만 만든다. */
    public static JComponent buildCard(Kind kind, String title, String message, FilmoaButton... buttons) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 14, BG_WINDOW);
        card.setBorderColor(BORDER_DEFAULT);
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 14, 18));

        RoundedPanel tile = new RoundedPanel(new GridBagLayout(), 10, kind.tileColor);
        tile.add(new JLabel(kind.icon()));
        Dimension tileSize = new Dimension(38, 38);
        tile.setPreferredSize(tileSize);
        tile.setMinimumSize(tileSize);
        tile.setMaximumSize(tileSize);
        tile.setAlignmentY(Component.TOP_ALIGNMENT);

        int textWidth = CARD_WIDTH - 2 - 36 - 38 - 12;
        // 글 칸 폭을 고정해 긴 제목 때문에 칸이 눌리며 설명 줄바꿈이 어긋나지 않게 한다.
        JPanel text = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(textWidth, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setAlignmentY(Component.TOP_ALIGNMENT);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FilmoaFonts.popupTitle());
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        TextBlock body = new TextBlock(message, FilmoaFonts.caption(), TEXT_SECONDARY, 1.6f, StyleConstants.ALIGN_LEFT);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.preferredSizeForWidth(textWidth); // 폭만 고정하고 높이는 표시될 때 글꼴 측정값으로 계산
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(body);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
        top.add(tile);
        top.add(Box.createHorizontalStrut(12));
        top.add(text);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        for (int i = 0; i < buttons.length; i++) {
            if (i > 0) {
                buttonRow.add(Box.createHorizontalStrut(6));
            }
            buttonRow.add(buttons[i]);
        }

        card.add(top, BorderLayout.CENTER);
        card.add(buttonRow, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(CARD_WIDTH, card.getPreferredSize().height));
        return card;
    }

    private static boolean supportsTranslucency() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        return device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
    }

    private static JPanel wrapOpaque(JComponent card) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_WINDOW);
        panel.add(card);
        return panel;
    }

    /** 카드 둘레에 옅은 그림자(0 12 16 rgba(0,0,0,.12))를 흉내 내 그린다. */
    private static final class ShadowPanel extends JPanel {
        ShadowPanel(JComponent card) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(SHADOW / 2, SHADOW, SHADOW + 8, SHADOW));
            add(card);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x = SHADOW;
                int y = SHADOW / 2 + 6;
                int w = getWidth() - SHADOW * 2;
                int h = getHeight() - SHADOW / 2 - SHADOW - 8;
                for (int i = SHADOW; i > 0; i -= 2) {
                    g2.setColor(new Color(0, 0, 0, 3)); // 겹칠수록 진해져 가운데로 갈수록 자연스럽게 짙어진다
                    g2.fill(new RoundRectangle2D.Float(x - i / 2f, y - i / 4f, w + i, h + i, 28 + i, 28 + i));
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
