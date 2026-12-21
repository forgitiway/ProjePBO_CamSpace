import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public Login() {
        setTitle("CamSpace | Login");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        JPanel PanelKiri = new JPanel();
        PanelKiri.setBackground(Theme.NAVY);
        PanelKiri.setLayout(new BoxLayout(PanelKiri, BoxLayout.Y_AXIS));
        PanelKiri.setBorder(new EmptyBorder(100, 50, 80, 50));

        JPanel logoBox = Theme.createLogoBox(110, 110);

        JLabel slogan1 = new JLabel("Kelola Peralatan,");
        slogan1.setFont(new Font("Arial", Font.BOLD, 34));
        slogan1.setForeground(Color.WHITE);
        slogan1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel slogan2 = new JLabel("Kelola Kreativitas.");
        slogan2.setFont(new Font("Arial", Font.BOLD, 34));
        slogan2.setForeground(Color.WHITE);
        slogan2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc1 = new JLabel("Sistem manajemen peminjaman kamera dan");
        desc1.setFont(new Font("Arial", Font.PLAIN, 18));
        desc1.setForeground(Theme.SUBTITLE_LIGHT);
        desc1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc2 = new JLabel("peralatan produksi konten.");
        desc2.setFont(new Font("Arial", Font.PLAIN, 18));
        desc2.setForeground(Theme.SUBTITLE_LIGHT);
        desc2.setAlignmentX(Component.LEFT_ALIGNMENT);

        PanelKiri.add(Box.createVerticalGlue());
        PanelKiri.add(logoBox);
        PanelKiri.add(Box.createVerticalStrut(45));
        PanelKiri.add(slogan1);
        PanelKiri.add(slogan2);
        PanelKiri.add(Box.createVerticalStrut(25));
        PanelKiri.add(desc1);
        PanelKiri.add(desc2);
        PanelKiri.add(Box.createVerticalGlue());

        JPanel PanelKanan = new JPanel(new GridBagLayout());
        PanelKanan.setBackground(Theme.BACKGROUND);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(420, 480));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(50, 45, 45, 45));

        JLabel welcome = new JLabel("Selamat Datang!");
        welcome.setFont(new Font("Arial", Font.BOLD, 29));
        welcome.setForeground(Theme.NAVY);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Silakan login ke akun Anda");
        subtitle.setFont(new Font("Arial", Font.BOLD, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 15));
        usernameLabel.setForeground(Theme.TEXT);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 15));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setPreferredSize(new Dimension(330, 42));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(5, 10, 5, 10)
        ));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 15));
        passwordLabel.setForeground(Theme.TEXT);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);


        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setPreferredSize(new Dimension(330, 42));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(5, 10, 5, 10)
        ));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox lihatPassword = new JCheckBox("Lihat Password");
        lihatPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        lihatPassword.setBackground(Color.WHITE);
        lihatPassword.setForeground(Theme.TEXT);
        lihatPassword.setFocusPainted(false);
        lihatPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        char echoChar = passwordField.getEchoChar();

        lihatPassword.addActionListener(e -> {
            if (lihatPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(echoChar);
            }
        });

        JButton loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(Theme.BLUE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setPreferredSize(new Dimension(330, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        registerRow.setBackground(Color.WHITE);
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel registerLabel = new JLabel("Belum punya akun? Daftar di sini");
        registerLabel.setForeground(Theme.BLUE);
        registerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerRow.add(registerLabel);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Username dan password wajib diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loginButton.setEnabled(false);
            loginButton.setText("MEMPROSES...");
            new Thread(() -> {
                try {
                    Pengguna user = penggunaDAO.login(username, password);
                    SwingUtilities.invokeLater(() -> {
                        if (user != null) {
                            user.tampilkanInformasi();
                            new Dashboard(user).setVisible(true);
                            dispose();
                        } else {
                            loginButton.setEnabled(true);
                            loginButton.setText("LOGIN");
                            JOptionPane.showMessageDialog(
                                this,
                                "Username atau password salah.",
                                "Login Gagal",
                                JOptionPane.WARNING_MESSAGE
                            );
                        }
                    });
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        loginButton.setEnabled(true);
                        loginButton.setText("LOGIN");
                        JOptionPane.showMessageDialog(
                            this,
                            "Login gagal. Pastikan database CamSpace sudah aktif.\n"
                            + ex.getMessage(),
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                        );
                    });
                }
            }, "Thread-Login").start();
        });

        registerLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new Registrasi().setVisible(true);
                dispose();
            }
        });

        formPanel.add(welcome);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(subtitle);

        formPanel.add(Box.createVerticalStrut(32));
        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(usernameField);

        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(passwordField);

        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(lihatPassword);

        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(loginButton);

        formPanel.add(Box.createVerticalStrut(24));
        formPanel.add(registerRow);

        PanelKanan.add(formPanel);

        mainPanel.add(PanelKiri);
        mainPanel.add(PanelKanan);

        add(mainPanel);
        getRootPane().setDefaultButton(loginButton);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}