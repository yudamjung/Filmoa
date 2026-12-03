package com.filmoa.ui.main;

import com.filmoa.data.MovieRepository;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.component.SearchField;
import com.filmoa.ui.component.SegmentedControl;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;
import com.filmoa.ui.form.AddRecordDialog;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;


import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ACCENT;

/**
 * 메인 창(JFrame, BorderLayout). 1000×650으로 열고 최소 900×600, 크기 조절 가능, 화면 가운데에 띄운다.
 * 위: 로고 · [내 영화|통계] · 검색 · 기록 추가 / 가운데: CardLayout으로 화면 전환.
 */
public class MainFrame extends JFrame {

    private static final String VIEW_MOVIES = "movies";
    private static final String VIEW_STATS = "stats";

    private final CardLayout views = new CardLayout();
    private final JPanel viewPanel = new JPanel(views);
    private final SegmentedControl segmented = new SegmentedControl("내 영화", "통계");
    private final SearchField searchField = new SearchField("영화 제목 검색");
    private final MyMoviesPanel myMovies;
    private final StatsPanel statsPanel;
    private final MovieRepository repository;
    private JRadioButtonMenuItem moviesMenuItem;
    private JRadioButtonMenuItem statsMenuItem;

    public MainFrame(MovieRepository repository) {
        super("Filmoa");
        this.repository = repository;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_WINDOW);

        myMovies = new MyMoviesPanel(repository, this::openAddRecord);
        myMovies.setOnQueryCleared(() -> searchField.setText(""));

        viewPanel.setOpaque(false);
        viewPanel.add(myMovies, VIEW_MOVIES);
        statsPanel = new StatsPanel(repository, () -> showView(0));
        viewPanel.add(statsPanel, VIEW_STATS);

        setJMenuBar(buildMenuBar());
        add(buildHeader(), BorderLayout.NORTH);
        add(viewPanel, BorderLayout.CENTER);

        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // 시작할 때 검색창에 커서가 가지 않게 한다(플레이스홀더가 그대로 보이도록).
        myMovies.setFocusable(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                myMovies.requestFocusInWindow();
            }
        });
    }

    /** 저장소 내용이 화면 밖에서 바뀌었을 때(예: 데모 포스터를 TMDB에서 받아 옴) 목록과 통계를 다시 그린다. */
    public void reloadMovies() {
        myMovies.reload();
        statsPanel.refresh();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setBackground(BG_WINDOW);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        header.setPreferredSize(new Dimension(0, 56));

        JLabel logo = new JLabel("Filmoa", FilmoaIcons.logo(), JLabel.LEADING);
        logo.setIconTextGap(8);
        logo.setFont(FilmoaFonts.logo());
        logo.setForeground(TEXT_ACCENT);

        segmented.setOnChange(this::showView);
        searchField.setOnSearch(myMovies::search);

        // 통계에서 검색창을 숨겨도 자리는 남겨 헤더가 다시 배치되지 않게 한다.
        JPanel searchSlot = new JPanel(new BorderLayout());
        searchSlot.setOpaque(false);
        searchSlot.setMinimumSize(searchField.getMinimumSize());
        searchSlot.setPreferredSize(searchField.getPreferredSize());
        searchSlot.setMaximumSize(searchField.getMaximumSize());
        searchSlot.add(searchField);

        FilmoaButton add = new FilmoaButton("기록 추가", FilmoaButton.Kind.PRIMARY, FilmoaIcons.plus(), null);
        add.addActionListener(e -> openAddRecord());

        header.add(logo);
        header.add(Box.createHorizontalStrut(16));
        header.add(segmented);
        header.add(Box.createHorizontalStrut(16));
        header.add(searchSlot);
        header.add(Box.createHorizontalGlue());
        header.add(Box.createHorizontalStrut(16));
        header.add(add);
        return header;
    }

    /** JMenuBar + JMenu: 파일 / 보기 / 도움말. */
    private JMenuBar buildMenuBar() {
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx(); // Windows: Ctrl, macOS: ⌘
        JMenuBar bar = new JMenuBar();

        JMenu file = menu("파일");
        file.add(item("기록 추가", KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcut), this::openAddRecord));
        file.addSeparator();
        file.add(item("종료", KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcut),
                () -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING))));

        JMenu view = menu("보기");
        ButtonGroup viewGroup = new ButtonGroup();
        moviesMenuItem = radio("내 영화", KeyStroke.getKeyStroke(KeyEvent.VK_1, shortcut), () -> showView(0));
        statsMenuItem = radio("통계", KeyStroke.getKeyStroke(KeyEvent.VK_2, shortcut), () -> showView(1));
        moviesMenuItem.setSelected(true);
        viewGroup.add(moviesMenuItem);
        viewGroup.add(statsMenuItem);
        view.add(moviesMenuItem);
        view.add(statsMenuItem);
        view.addSeparator();
        ButtonGroup themeGroup = new ButtonGroup();
        JRadioButtonMenuItem light = radio("라이트 테마", null, () -> { });
        light.setSelected(true);
        // TODO(다크 테마, Could): 색 토큰에 다크 값을 추가한 뒤 FlatDarkLaf로 바꾸고 화면을 다시 그린다.
        JRadioButtonMenuItem dark = radio("다크 테마", null, () -> { });
        dark.setEnabled(false);
        dark.setToolTipText("다음 버전에서 지원할 예정이에요");
        themeGroup.add(light);
        themeGroup.add(dark);
        view.add(light);
        view.add(dark);

        JMenu help = menu("도움말");
        help.add(item("앱 정보", null, () -> new AboutDialog(this).setVisible(true)));

        bar.add(file);
        bar.add(view);
        bar.add(help);
        return bar;
    }

    private static JMenu menu(String text) {
        JMenu menu = new JMenu(text);
        menu.setFont(FilmoaFonts.body());
        return menu;
    }

    private static JMenuItem item(String text, KeyStroke accelerator, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        configure(item, accelerator, action);
        return item;
    }

    private static JRadioButtonMenuItem radio(String text, KeyStroke accelerator, Runnable action) {
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(text);
        configure(item, accelerator, action);
        return item;
    }

    private static void configure(JMenuItem item, KeyStroke accelerator, Runnable action) {
        item.setFont(FilmoaFonts.body());
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        item.addActionListener(e -> action.run());
    }

    /** 0 = 내 영화, 1 = 통계. 세그먼트·메뉴 어느 쪽에서 바꿔도 둘 다 맞춘다. */
    private void showView(int index) {
        views.show(viewPanel, index == 0 ? VIEW_MOVIES : VIEW_STATS);
        segmented.setSelectedIndex(index);
        (index == 0 ? moviesMenuItem : statsMenuItem).setSelected(true);
        searchField.setVisible(index == 0); // 검색은 내 영화에서만
        if (index == 1) {
            statsPanel.refresh(); // 통계는 볼 때마다 최신 기록으로 다시 계산
        }
    }

    private void openAddRecord() {
        AddRecordDialog dialog = new AddRecordDialog(this, repository);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            reloadMovies();
        }
    }
}
