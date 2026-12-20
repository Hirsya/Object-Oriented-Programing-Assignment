import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private JTextField tfUser;
    private JPasswordField pfPass;
    private JTextField tfRegUser;
    private JPasswordField pfRegPass;
    private JPasswordField pfRegConfirm;

    private Theme.RoundButton btnLogin;
    private Theme.RoundButton btnRegister;
    private JLabel lblLoginStatus;
    private JLabel lblRegStatus;

    public LoginFrame() {
        super("BobFemme - Login");
        Theme.applyAppIcon(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        setContentPane(buildRoot());
    }

    private JComponent buildRoot() {
        Theme.GradientPanel root = new Theme.GradientPanel(new GridBagLayout());
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(32, 0));
        card.setPreferredSize(new Dimension(880, 540));
        card.setBorder(new EmptyBorder(30, 34, 30, 34));

        JPanel brand = new JPanel(new BorderLayout(0, 8));
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(340, 0));

        JLabel img = new JLabel();
        ImageIcon icon = Theme.loadIcon("assets/femme-idle.jpg", 330);
        if (icon != null) {
            img.setIcon(icon);
        }
        img.setHorizontalAlignment(SwingConstants.CENTER);
        brand.add(img, BorderLayout.CENTER);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("BobFemme");
        title.setFont(Theme.font(Font.BOLD, 36));
        title.setForeground(Theme.ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Click - Upgrade - Rule the leaderboard");
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandText.add(title);
        brandText.add(Box.createVerticalStrut(4));
        brandText.add(sub);
        brand.add(brandText, BorderLayout.SOUTH);

        card.add(brand, BorderLayout.WEST);
        card.add(buildForms(), BorderLayout.CENTER);
        root.add(card);
        return root;
    }

    private JComponent buildForms() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        cards.setOpaque(false);
        cards.add(buildLoginPanel(), "login");
        cards.add(buildRegisterPanel(), "register");
        wrapper.add(cards, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildLoginPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Login untuk melanjutkan klikmu.");
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfUser = new JTextField();
        Theme.styleField(tfUser);
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        pfPass = new JPasswordField();
        Theme.styleField(pfPass);
        pfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pfPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        pfPass.addActionListener(e -> doLogin());

        btnLogin = new Theme.RoundButton("Login", Theme.ACCENT, Color.WHITE);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.addActionListener(e -> doLogin());

        lblLoginStatus = new JLabel(" ");
        lblLoginStatus.setFont(Theme.font(Font.PLAIN, 13));
        lblLoginStatus.setForeground(Theme.MUTED);
        lblLoginStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton toRegister = Theme.linkButton("Belum punya akun? Daftar di sini");
        toRegister.addActionListener(e -> {
            lblRegStatus.setText(" ");
            cardLayout.show(cards, "register");
        });

        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(26));
        p.add(fieldLabel("Username"));
        p.add(Box.createVerticalStrut(6));
        p.add(tfUser);
        p.add(Box.createVerticalStrut(14));
        p.add(fieldLabel("Password"));
        p.add(Box.createVerticalStrut(6));
        p.add(pfPass);
        p.add(Box.createVerticalStrut(22));
        p.add(btnLogin);
        p.add(Box.createVerticalStrut(12));
        p.add(lblLoginStatus);
        p.add(Box.createVerticalStrut(8));
        p.add(toRegister);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JComponent buildRegisterPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create account");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Daftar dulu, lalu mulai klik.");
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfRegUser = new JTextField();
        Theme.styleField(tfRegUser);
        tfRegUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tfRegUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        pfRegPass = new JPasswordField();
        Theme.styleField(pfRegPass);
        pfRegPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pfRegPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        pfRegConfirm = new JPasswordField();
        Theme.styleField(pfRegConfirm);
        pfRegConfirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pfRegConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        pfRegConfirm.addActionListener(e -> doRegister());

        btnRegister = new Theme.RoundButton("Register", Theme.ACCENT, Color.WHITE);
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnRegister.addActionListener(e -> doRegister());

        lblRegStatus = new JLabel(" ");
        lblRegStatus.setFont(Theme.font(Font.PLAIN, 13));
        lblRegStatus.setForeground(Theme.MUTED);
        lblRegStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton toLogin = Theme.linkButton("Sudah punya akun? Login di sini");
        toLogin.addActionListener(e -> {
            lblLoginStatus.setText(" ");
            cardLayout.show(cards, "login");
        });

        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));
        p.add(fieldLabel("Username"));
        p.add(Box.createVerticalStrut(6));
        p.add(tfRegUser);
        p.add(Box.createVerticalStrut(12));
        p.add(fieldLabel("Password"));
        p.add(Box.createVerticalStrut(6));
        p.add(pfRegPass);
        p.add(Box.createVerticalStrut(12));
        p.add(fieldLabel("Konfirmasi Password"));
        p.add(Box.createVerticalStrut(6));
        p.add(pfRegConfirm);
        p.add(Box.createVerticalStrut(20));
        p.add(btnRegister);
        p.add(Box.createVerticalStrut(12));
        p.add(lblRegStatus);
        p.add(Box.createVerticalStrut(8));
        p.add(toLogin);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 13));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void doLogin() {
        String username = tfUser.getText().trim();
        String password = new String(pfPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            setStatus(lblLoginStatus, "Username dan password wajib diisi.", Theme.DANGER);
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Memeriksa...");
        setStatus(lblLoginStatus, " ", Theme.MUTED);

        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                int id = BobFemme.login(username, password);
                BobFemme.Stats stats = id == -1 ? null : BobFemme.loadStats(id);
                return new Object[]{id, stats};
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                try {
                    Object[] result = get();
                    int id = (Integer) result[0];
                    if (id == -1) {
                        setStatus(lblLoginStatus, "Username atau password salah.", Theme.DANGER);
                        return;
                    }
                    BobFemme.Stats stats = (BobFemme.Stats) result[1];
                    if (stats == null) {
                        setStatus(lblLoginStatus, "Data pemain tidak ditemukan.", Theme.DANGER);
                        return;
                    }
                    GameFrame game = new GameFrame(id, username, stats);
                    game.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    setStatus(lblLoginStatus, "Gagal terhubung ke database.", Theme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void doRegister() {
        String username = tfRegUser.getText().trim();
        String password = new String(pfRegPass.getPassword());
        String confirm = new String(pfRegConfirm.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            setStatus(lblRegStatus, "Username dan password wajib diisi.", Theme.DANGER);
            return;
        }
        if (password.length() < 3) {
            setStatus(lblRegStatus, "Password minimal 3 karakter.", Theme.DANGER);
            return;
        }
        if (!password.equals(confirm)) {
            setStatus(lblRegStatus, "Konfirmasi password tidak cocok.", Theme.DANGER);
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Mendaftar...");
        setStatus(lblRegStatus, " ", Theme.MUTED);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return BobFemme.register(username, password);
            }

            @Override
            protected void done() {
                btnRegister.setEnabled(true);
                btnRegister.setText("Register");
                try {
                    if (get()) {
                        setStatus(lblLoginStatus, "Akun berhasil dibuat. Silakan login.", Theme.SUCCESS);
                        tfUser.setText(username);
                        pfPass.setText("");
                        tfRegUser.setText("");
                        pfRegPass.setText("");
                        pfRegConfirm.setText("");
                        lblRegStatus.setText(" ");
                        cardLayout.show(cards, "login");
                    } else {
                        setStatus(lblRegStatus, "Username sudah dipakai atau database tidak tersedia.", Theme.DANGER);
                    }
                } catch (Exception ex) {
                    setStatus(lblRegStatus, "Gagal terhubung ke database.", Theme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void setStatus(JLabel label, String text, Color color) {
        label.setText(text);
        label.setForeground(color);
    }
}
