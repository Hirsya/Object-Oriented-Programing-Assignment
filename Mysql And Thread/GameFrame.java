import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.concurrent.*;

public class GameFrame extends JFrame {
    private final int accountId;
    private final String username;
    private final Object lock = new Object();

    private long clicks;
    private int clickPower;
    private int autoPerSec;
    private boolean confirmUpgrade;
    private boolean showFeedback;
    private boolean dirty;
    private boolean saveErrorShown;

    private JPanel toastPanel;
    private Timer toastTimer;

    private final ScheduledExecutorService scheduler;

    private final JLabel lblClicks = new JLabel("0");
    private final JLabel lblPerClick = new JLabel();
    private final JLabel lblAuto = new JLabel();
    private final JLabel lblStatus = new JLabel(" ");
    private final Theme.RoundButton btnBuyPower = new Theme.RoundButton("Beli", Theme.ACCENT, Color.WHITE);
    private final Theme.RoundButton btnBuyAuto = new Theme.RoundButton("Beli", Theme.ACCENT, Color.WHITE);

    private JButton btnClick;
    private ImageIcon iconIdle;
    private ImageIcon iconClicked;
    private Timer clickResetTimer;

    private final DefaultTableModel leaderboardModel =
            new DefaultTableModel(new String[]{"#", "Player", "Clicks"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public GameFrame(int accountId, String username, BobFemme.Stats stats) {
        super("BobFemme - " + username);
        Theme.applyAppIcon(this);
        this.accountId = accountId;
        this.username = username;
        this.clicks = stats.clicks;
        this.clickPower = stats.clickPower;
        this.autoPerSec = stats.autoPerSec;
        this.confirmUpgrade = stats.confirmUpgrade;
        this.showFeedback = stats.showFeedback;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
        setContentPane(buildRoot());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                positionToast();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
                dispose();
            }
        });

        scheduler = Executors.newScheduledThreadPool(2, r -> {
            Thread t = new Thread(r, "bobfemme-worker");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::tick, 1, 1, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::refreshLeaderboard, 0, 5, TimeUnit.SECONDS);
        refreshLabels();
    }

    private JComponent buildRoot() {
        Theme.GradientPanel root = new Theme.GradientPanel(new BorderLayout(16, 16));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildClickCard(), BorderLayout.WEST);
        root.add(buildRightColumn(), BorderLayout.CENTER);
        return root;
    }

    private JComponent buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel logo = new JLabel("BobFemme");
        logo.setFont(Theme.font(Font.BOLD, 28));
        logo.setForeground(Theme.ACCENT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        Theme.RoundPanel chip = new Theme.RoundPanel(new FlowLayout(FlowLayout.CENTER, 12, 7), Theme.PINK_SOFT, 18);
        JLabel userLabel = new JLabel(username);
        userLabel.setFont(Theme.font(Font.BOLD, 14));
        userLabel.setForeground(Theme.ACCENT_DARK);
        chip.add(userLabel);

        Theme.RoundButton btnSettings = new Theme.RoundButton("Pengaturan", Theme.PINK, Theme.TEXT);
        btnSettings.addActionListener(e -> openSettings());

        Theme.RoundButton btnLogout = new Theme.RoundButton("Logout", Theme.ACCENT_DARK, Color.WHITE);
        btnLogout.addActionListener(e -> logout());

        right.add(chip);
        right.add(btnSettings);
        right.add(btnLogout);

        top.add(logo, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JComponent buildClickCard() {
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(420, 0));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Tap the Femme", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 20));
        title.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);

        iconIdle = Theme.loadIcon("assets/femme-idle.jpg", 320);
        iconClicked = Theme.loadIcon("assets/femme-clicked.jpg", 320);

        btnClick = new JButton();
        btnClick.setBorderPainted(false);
        btnClick.setContentAreaFilled(false);
        btnClick.setFocusPainted(false);
        btnClick.setOpaque(false);
        btnClick.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (iconIdle != null) {
            btnClick.setIcon(iconIdle);
        }
        btnClick.addActionListener(e -> handleClick());

        clickResetTimer = new Timer(120, e -> {
            if (iconIdle != null) {
                btnClick.setIcon(iconIdle);
            }
        });
        clickResetTimer.setRepeats(false);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(btnClick);
        card.add(center, BorderLayout.CENTER);

        JPanel stats = new JPanel();
        stats.setOpaque(false);
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));

        lblClicks.setFont(Theme.font(Font.BOLD, 42));
        lblClicks.setForeground(Theme.ACCENT);
        lblClicks.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel clickWord = new JLabel("total clicks");
        clickWord.setFont(Theme.font(Font.PLAIN, 13));
        clickWord.setForeground(Theme.MUTED);
        clickWord.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblPerClick.setFont(Theme.font(Font.BOLD, 13));
        lblPerClick.setForeground(Theme.ACCENT_DARK);
        lblAuto.setFont(Theme.font(Font.BOLD, 13));
        lblAuto.setForeground(Theme.ACCENT_DARK);

        Theme.RoundPanel pill1 = new Theme.RoundPanel(new FlowLayout(FlowLayout.CENTER, 10, 5), Theme.PINK_SOFT, 16);
        pill1.add(lblPerClick);
        Theme.RoundPanel pill2 = new Theme.RoundPanel(new FlowLayout(FlowLayout.CENTER, 10, 5), Theme.PINK_SOFT, 16);
        pill2.add(lblAuto);

        JPanel pills = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        pills.setOpaque(false);
        pills.add(pill1);
        pills.add(pill2);

        stats.add(lblClicks);
        stats.add(clickWord);
        stats.add(Box.createVerticalStrut(10));
        stats.add(pills);
        card.add(stats, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildRightColumn() {
        JPanel right = new JPanel(new BorderLayout(0, 14));
        right.setOpaque(false);
        right.add(buildUpgradeCard(), BorderLayout.NORTH);
        right.add(buildLeaderboardCard(), BorderLayout.CENTER);

        lblStatus.setFont(Theme.font(Font.PLAIN, 12));
        lblStatus.setForeground(Theme.MUTED);
        lblStatus.setBorder(new EmptyBorder(0, 8, 0, 0));
        right.add(lblStatus, BorderLayout.SOUTH);
        return right;
    }

    private JComponent buildUpgradeCard() {
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Upgrade Shop");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Belanjakan click-mu untuk naik level");
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.MUTED);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);
        card.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);
        grid.add(buildUpgradeItem(
                "Strong Finger",
                "Tambah +1 click setiap klik",
                "Naikkan click power",
                btnBuyPower,
                this::buyPower));
        grid.add(buildUpgradeItem(
                "Auto Clicker",
                "Tambah +1 click otomatis per detik",
                "Jalan di background thread",
                btnBuyAuto,
                this::buyAuto));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildUpgradeItem(String name, String desc, String note,
                                        Theme.RoundButton button, Runnable action) {
        Theme.RoundPanel item = new Theme.RoundPanel(new BorderLayout(0, 8), Theme.PINK_SOFT, 18);
        item.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblName = new JLabel(name);
        lblName.setFont(Theme.font(Font.BOLD, 15));
        lblName.setForeground(Theme.TEXT);

        JLabel lblDesc = new JLabel("<html>" + desc
                + "<br><span style='color:#8B6B7D'>" + note + "</span></html>");
        lblDesc.setFont(Theme.font(Font.PLAIN, 12));
        lblDesc.setForeground(Theme.MUTED);

        button.addActionListener(e -> action.run());

        item.add(lblName, BorderLayout.NORTH);
        item.add(lblDesc, BorderLayout.CENTER);
        item.add(button, BorderLayout.SOUTH);
        return item;
    }

    private JComponent buildLeaderboardCard() {
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Leaderboard");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Top 10 pemain - refresh otomatis tiap 5 detik");
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.MUTED);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);

        JTable table = new JTable(leaderboardModel);
        Theme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focused, row, column);
                setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!selected) {
                    Object player = t.getValueAt(row, 1);
                    boolean me = username.equals(player);
                    c.setBackground(me ? Theme.PINK_SOFT : Theme.CARD);
                    c.setForeground(me ? Theme.ACCENT_DARK : Theme.TEXT);
                    c.setFont(me ? Theme.font(Font.BOLD, 14) : Theme.font(Font.PLAIN, 14));
                }
                return c;
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new Theme.RoundedBorder(Theme.BORDER, 1, 14));
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setOpaque(false);

        card.add(head, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void handleClick() {
        synchronized (lock) {
            clicks += clickPower;
            dirty = true;
        }
        refreshLabels();
        if (iconClicked != null) {
            btnClick.setIcon(iconClicked);
        }
        clickResetTimer.restart();
    }

    private void buyPower() {
        int cost;
        long current;
        synchronized (lock) {
            cost = 10 * clickPower;
            current = clicks;
        }
        if (current < cost) {
            showToast("Click belum cukup",
                    "Butuh " + fmt(cost) + " click, kamu punya " + fmt(current)
                            + " (kurang " + fmt(cost - current) + ").",
                    false);
            return;
        }
        if (!askConfirm("Strong Finger", "Menambah +1 click setiap kali klik", cost, current)) {
            return;
        }
        String detail;
        synchronized (lock) {
            if (clicks < cost) {
                return;
            }
            clicks -= cost;
            clickPower++;
            dirty = true;
            detail = "Click power sekarang +" + clickPower + ". Sisa click: " + fmt(clicks) + ".";
        }
        refreshLabels();
        setStatus("Strong Finger dibeli!", Theme.SUCCESS);
        showToast("Strong Finger berhasil dibeli!", detail, true);
    }

    private void buyAuto() {
        int cost;
        long current;
        synchronized (lock) {
            cost = 25 * (autoPerSec + 1);
            current = clicks;
        }
        if (current < cost) {
            showToast("Click belum cukup",
                    "Butuh " + fmt(cost) + " click, kamu punya " + fmt(current)
                            + " (kurang " + fmt(cost - current) + ").",
                    false);
            return;
        }
        if (!askConfirm("Auto Clicker", "Menambah +1 click otomatis per detik", cost, current)) {
            return;
        }
        String detail;
        synchronized (lock) {
            if (clicks < cost) {
                return;
            }
            clicks -= cost;
            autoPerSec++;
            dirty = true;
            detail = "Sekarang +" + autoPerSec + " click otomatis per detik. Sisa click: " + fmt(clicks) + ".";
        }
        refreshLabels();
        setStatus("Auto Clicker dibeli!", Theme.SUCCESS);
        showToast("Auto Clicker berhasil dibeli!", detail, true);
    }

    private boolean askConfirm(String itemName, String effect, int cost, long currentClicks) {
        boolean ask;
        synchronized (lock) {
            ask = confirmUpgrade;
        }
        if (!ask) {
            return true;
        }
        boolean[] skip = {false};
        boolean confirmed = Dialogs.confirmUpgrade(this, itemName, effect, cost, currentClicks, skip);
        if (confirmed && skip[0]) {
            synchronized (lock) {
                confirmUpgrade = false;
                dirty = true;
            }
        }
        return confirmed;
    }

    private void openSettings() {
        boolean confirm;
        boolean feedback;
        synchronized (lock) {
            confirm = confirmUpgrade;
            feedback = showFeedback;
        }
        boolean[] result = Dialogs.showSettings(this, confirm, feedback);
        if (result == null) {
            return;
        }
        synchronized (lock) {
            confirmUpgrade = result[0];
            showFeedback = result[1];
            dirty = true;
        }
        if (result[1]) {
            showToast("Pengaturan disimpan",
                    "Konfirmasi upgrade: " + (result[0] ? "ON" : "OFF") + " - Notifikasi feedback: ON",
                    true);
        }
    }

    private void tick() {
        long snapshotClicks;
        int powerSnapshot;
        int autoSnapshot;
        boolean confirmSnapshot;
        boolean feedbackSnapshot;
        boolean saveNow;

        synchronized (lock) {
            if (autoPerSec > 0) {
                clicks += autoPerSec;
                dirty = true;
            }
            saveNow = dirty;
            snapshotClicks = clicks;
            powerSnapshot = clickPower;
            autoSnapshot = autoPerSec;
            confirmSnapshot = confirmUpgrade;
            feedbackSnapshot = showFeedback;
            if (saveNow) {
                dirty = false;
            }
        }

        if (saveNow) {
            boolean ok = BobFemme.saveStats(accountId, snapshotClicks, powerSnapshot, autoSnapshot,
                    confirmSnapshot, feedbackSnapshot);
            if (!ok) {
                synchronized (lock) {
                    dirty = true;
                }
                setStatusAsync("Gagal menyimpan - cek koneksi database", Theme.DANGER);
                if (!saveErrorShown) {
                    saveErrorShown = true;
                    showToast("Gagal menyimpan ke database",
                            "Perubahan akan dicoba lagi otomatis.", false);
                }
            } else {
                setStatusAsync("Tersimpan otomatis", Theme.MUTED);
                if (saveErrorShown) {
                    saveErrorShown = false;
                    showToast("Tersambung kembali", "Data berhasil disimpan ke database.", true);
                }
            }
        }

        SwingUtilities.invokeLater(this::refreshLabels);
    }

    private void refreshLabels() {
        long c;
        int p;
        int a;
        synchronized (lock) {
            c = clicks;
            p = clickPower;
            a = autoPerSec;
        }
        int powerCost = 10 * p;
        int autoCost = 25 * (a + 1);

        lblClicks.setText(fmt(c));
        lblPerClick.setText("Per klik: +" + p);
        lblAuto.setText("Auto: " + a + " / detik");
        btnBuyPower.setText("Beli - " + fmt(powerCost));
        btnBuyAuto.setText("Beli - " + fmt(autoCost));
    }

    private void refreshLeaderboard() {
        List<String[]> rows = BobFemme.leaderboard(10);
        SwingUtilities.invokeLater(() -> {
            leaderboardModel.setRowCount(0);
            int rank = 1;
            for (String[] row : rows) {
                long value = 0;
                try {
                    value = Long.parseLong(row[1]);
                } catch (NumberFormatException ignored) {
                }
                leaderboardModel.addRow(new Object[]{rank++, row[0], String.format("%,d", value)});
            }
        });
    }

    private void setStatus(String text, Color color) {
        lblStatus.setText(text);
        lblStatus.setForeground(color);
    }

    private void setStatusAsync(String text, Color color) {
        SwingUtilities.invokeLater(() -> setStatus(text, color));
    }

    private void showToast(String title, String message, boolean success) {
        boolean enabled;
        synchronized (lock) {
            enabled = showFeedback;
        }
        if (!enabled) {
            return;
        }
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> showToast(title, message, success));
            return;
        }
        hideToast();

        Color accent = success ? Theme.ACCENT_DARK : Theme.DANGER;
        Color bg = success ? Theme.PINK_SOFT : new Color(0xFCE4EA);

        Theme.RoundPanel panel = new Theme.RoundPanel(new BorderLayout(12, 0), bg, 18);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new Theme.RoundedBorder(success ? Theme.PINK_DEEP : Theme.DANGER, 1, 18),
                new EmptyBorder(10, 14, 10, 18)));

        Theme.RoundPanel badge = new Theme.RoundPanel(new GridBagLayout(), accent, 16);
        badge.setPreferredSize(new Dimension(32, 32));
        JLabel badgeText = new JLabel(success ? "OK" : "!");
        badgeText.setFont(Theme.font(Font.BOLD, 12));
        badgeText.setForeground(Color.WHITE);
        badge.add(badgeText);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.font(Font.BOLD, 13));
        lblTitle.setForeground(accent);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblMessage = new JLabel(message);
        lblMessage.setFont(Theme.font(Font.PLAIN, 12));
        lblMessage.setForeground(Theme.TEXT);
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(lblMessage);

        panel.add(badge, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);

        toastPanel = panel;
        positionToast();
        getRootPane().getLayeredPane().add(toastPanel, JLayeredPane.POPUP_LAYER);
        getRootPane().getLayeredPane().repaint();

        if (toastTimer == null) {
            toastTimer = new Timer(3200, e -> hideToast());
            toastTimer.setRepeats(false);
        }
        toastTimer.restart();
    }

    private void positionToast() {
        if (toastPanel == null) {
            return;
        }
        Dimension pref = toastPanel.getPreferredSize();
        int width = Math.min(pref.width, Math.max(200, getWidth() - 60));
        int x = Math.max(20, (getWidth() - width) / 2);
        toastPanel.setBounds(x, 14, width, pref.height);
        getRootPane().getLayeredPane().repaint();
    }

    private void hideToast() {
        if (toastTimer != null) {
            toastTimer.stop();
        }
        if (toastPanel != null) {
            getRootPane().getLayeredPane().remove(toastPanel);
            getRootPane().getLayeredPane().repaint();
            toastPanel = null;
        }
    }

    private String fmt(long value) {
        return String.format("%,d", value);
    }

    private void flush() {
        long c;
        int p;
        int a;
        boolean confirm;
        boolean feedback;
        synchronized (lock) {
            c = clicks;
            p = clickPower;
            a = autoPerSec;
            confirm = confirmUpgrade;
            feedback = showFeedback;
            dirty = false;
        }
        BobFemme.saveStats(accountId, c, p, a, confirm, feedback);
    }

    private void shutdown() {
        hideToast();
        scheduler.shutdownNow();
        flush();
    }

    private void logout() {
        shutdown();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

        private static class Dialogs {
        public static boolean confirmUpgrade(Component parent, String itemName, String effect,
                                             int cost, long currentClicks, boolean[] skipOut) {
            Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
            JDialog dialog = new JDialog(owner, "Konfirmasi Pembelian", Dialog.ModalityType.APPLICATION_MODAL);
            Theme.applyAppIcon(dialog);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setResizable(false);
    
            boolean[] result = {false};
    
            Theme.GradientPanel root = new Theme.GradientPanel(new GridBagLayout());
            Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 14));
            card.setPreferredSize(new Dimension(450, 320));
            card.setBorder(new EmptyBorder(22, 24, 20, 24));
    
            JPanel header = new JPanel();
            header.setOpaque(false);
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("Beli " + itemName + "?");
            title.setFont(Theme.font(Font.BOLD, 20));
            title.setForeground(Theme.TEXT);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel sub = new JLabel(effect);
            sub.setFont(Theme.font(Font.PLAIN, 13));
            sub.setForeground(Theme.MUTED);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(title);
            header.add(Box.createVerticalStrut(4));
            header.add(sub);
    
            Theme.RoundPanel info = new Theme.RoundPanel(new GridLayout(3, 2, 10, 6), Theme.PINK_SOFT, 16);
            info.setBorder(new EmptyBorder(12, 16, 12, 16));
            info.add(infoLabel("Harga"));
            info.add(infoValue(String.format("%,d clicks", cost), Theme.ACCENT));
            info.add(infoLabel("Click kamu sekarang"));
            info.add(infoValue(String.format("%,d clicks", currentClicks), Theme.TEXT));
            info.add(infoLabel("Sisa setelah beli"));
            info.add(infoValue(String.format("%,d clicks", Math.max(0, currentClicks - cost)), Theme.TEXT));
    
            JPanel center = new JPanel(new BorderLayout(0, 14));
            center.setOpaque(false);
            center.add(header, BorderLayout.NORTH);
            center.add(info, BorderLayout.CENTER);
    
            JCheckBox cbSkip = new JCheckBox("Jangan tampilkan konfirmasi ini lagi");
            Theme.styleCheckBox(cbSkip);
    
            JPanel south = new JPanel(new BorderLayout(0, 10));
            south.setOpaque(false);
            south.add(cbSkip, BorderLayout.NORTH);
    
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.setOpaque(false);
            Theme.RoundButton btnCancel = new Theme.RoundButton("Batal", Theme.PINK, Theme.TEXT);
            Theme.RoundButton btnBuy = new Theme.RoundButton("Beli", Theme.ACCENT, Color.WHITE);
            btnCancel.addActionListener(e -> {
                result[0] = false;
                dialog.dispose();
            });
            btnBuy.addActionListener(e -> {
                result[0] = true;
                if (skipOut != null) {
                    skipOut[0] = cbSkip.isSelected();
                }
                dialog.dispose();
            });
            buttons.add(btnCancel);
            buttons.add(btnBuy);
            south.add(buttons, BorderLayout.SOUTH);
    
            card.add(center, BorderLayout.CENTER);
            card.add(south, BorderLayout.SOUTH);
            root.add(card);
    
            dialog.setContentPane(root);
            dialog.getRootPane().registerKeyboardAction(
                    e -> {
                        result[0] = false;
                        dialog.dispose();
                    },
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            dialog.pack();
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
            return result[0];
        }
    
        public static boolean[] showSettings(Component parent, boolean confirmUpgrade, boolean showFeedback) {
            Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
            JDialog dialog = new JDialog(owner, "Pengaturan Notifikasi", Dialog.ModalityType.APPLICATION_MODAL);
            Theme.applyAppIcon(dialog);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setResizable(false);
    
            boolean[] result = new boolean[2];
            boolean[] saved = {false};
    
            Theme.GradientPanel root = new Theme.GradientPanel(new GridBagLayout());
            Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 14));
            card.setPreferredSize(new Dimension(450, 300));
            card.setBorder(new EmptyBorder(22, 24, 20, 24));
    
            JPanel header = new JPanel();
            header.setOpaque(false);
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("Pengaturan Notifikasi");
            title.setFont(Theme.font(Font.BOLD, 20));
            title.setForeground(Theme.TEXT);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel sub = new JLabel("Atur kapan BobFemme menampilkan konfirmasi dan feedback.");
            sub.setFont(Theme.font(Font.PLAIN, 13));
            sub.setForeground(Theme.MUTED);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(title);
            header.add(Box.createVerticalStrut(4));
            header.add(sub);
    
            JPanel options = new JPanel();
            options.setOpaque(false);
            options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
    
            JCheckBox cbConfirm = new JCheckBox("Konfirmasi sebelum membeli upgrade");
            Theme.styleCheckBox(cbConfirm);
            cbConfirm.setSelected(confirmUpgrade);
            JLabel hintConfirm = hint("Tampilkan dialog setuju/tidak setiap kali membeli upgrade.");
            JCheckBox cbFeedback = new JCheckBox("Tampilkan notifikasi feedback");
            Theme.styleCheckBox(cbFeedback);
            cbFeedback.setSelected(showFeedback);
            JLabel hintFeedback = hint("Tampilkan toast saat berhasil beli, click kurang, atau gagal simpan.");
    
            options.add(cbConfirm);
            options.add(Box.createVerticalStrut(4));
            options.add(hintConfirm);
            options.add(Box.createVerticalStrut(14));
            options.add(cbFeedback);
            options.add(Box.createVerticalStrut(4));
            options.add(hintFeedback);
    
            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            south.setOpaque(false);
            Theme.RoundButton btnCancel = new Theme.RoundButton("Batal", Theme.PINK, Theme.TEXT);
            Theme.RoundButton btnSave = new Theme.RoundButton("Simpan", Theme.ACCENT, Color.WHITE);
            btnCancel.addActionListener(e -> dialog.dispose());
            btnSave.addActionListener(e -> {
                result[0] = cbConfirm.isSelected();
                result[1] = cbFeedback.isSelected();
                saved[0] = true;
                dialog.dispose();
            });
            south.add(btnCancel);
            south.add(btnSave);
    
            card.add(header, BorderLayout.NORTH);
            card.add(options, BorderLayout.CENTER);
            card.add(south, BorderLayout.SOUTH);
            root.add(card);
    
            dialog.setContentPane(root);
            dialog.getRootPane().registerKeyboardAction(
                    e -> dialog.dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            dialog.pack();
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
            return saved[0] ? result : null;
        }
    
        private static JLabel infoLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(Theme.font(Font.PLAIN, 13));
            label.setForeground(Theme.MUTED);
            return label;
        }
    
        private static JLabel infoValue(String text, Color color) {
            JLabel label = new JLabel(text, SwingConstants.RIGHT);
            label.setFont(Theme.font(Font.BOLD, 14));
            label.setForeground(color);
            return label;
        }
    
        private static JLabel hint(String text) {
            JLabel label = new JLabel(text);
            label.setFont(Theme.font(Font.PLAIN, 12));
            label.setForeground(Theme.MUTED);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            label.setBorder(new EmptyBorder(0, 26, 0, 0));
            return label;
        }
    }
}
