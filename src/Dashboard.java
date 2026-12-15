import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Dashboard extends JFrame {

    private final Color NAVY = new Color(23, 43, 78);
    private final Color BACKGROUND = new Color(238, 246, 255);
    private final Color BLUE = new Color(40, 100, 232);
    private final Color TEXT = new Color(45, 45, 45);

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public Dashboard() {
        setTitle("CamSpace | Login");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        JPanel PanelKiri = new JPanel();
        PanelKiri.setBackground(NAVY);
        PanelKiri.setLayout(new BoxLayout(PanelKiri, BoxLayout.Y_AXIS));
        PanelKiri.setBorder(new EmptyBorder(120, 50, 80, 50));

        JLabel logo = new JLabel("CAMSPACE");
        logo.setFont(new Font("Arial", Font.BOLD, 40));
        logo.setForeground(Color.WHITE);

        JLabel slogan = new JLabel("<html>Kelola Peralatan,<br>Kelola Kreativitas.</html>");
        slogan.setFont(new Font("Arial", Font.BOLD, 34));
        slogan.setForeground(Color.WHITE);

        JLabel description = new JLabel("<html>Sistem manajemen peminjaman kamera dan peralatan<br>" + "produksi konten.</html>");
        description.setFont(new Font("Arial", Font.PLAIN, 18));
        description.setForeground(new Color(220, 230, 245));

        PanelKiri.add(Box.createVerticalGlue());
        PanelKiri.add(logo);
        PanelKiri.add(Box.createVerticalStrut(85));
        PanelKiri.add(slogan);
        PanelKiri.add(Box.createVerticalStrut(25));
        PanelKiri.add(description);
        PanelKiri.add(Box.createVerticalGlue());

        JPanel PanelKanan = new JPanel(new GridBagLayout());
        PanelKanan.setBackground(BACKGROUND);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(800, 500));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(55, 45, 50, 45));

        JLabel welcome = new JLabel("Selamat Datang!");
        welcome.setFont(new Font("Arial", Font.BOLD, 29));
        welcome.setForeground(NAVY);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Silakan login ke akun Anda");
        subtitle.setFont(new Font("Arial", Font.BOLD, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        usernameLabel.setForeground(TEXT);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setMaximumSize(new Dimension(480, 100));
        usernameField.setPreferredSize(new Dimension(480, 100));
        usernameField.setBorder(BorderFactory.createLineBorder(
            new Color(210, 215, 220)
        ));
        
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 16));
        passwordLabel.setForeground(TEXT);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setMaximumSize(new Dimension(480, 100));
        passwordField.setPreferredSize(new Dimension(480, 100));
        passwordField.setBorder(BorderFactory.createLineBorder(
            new Color(210, 215, 220)
        ));

        JButton loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(BLUE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(new Dimension(480, 43));
        loginButton.setPreferredSize(new Dimension(480, 43));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel registerLabel = new JLabel("<html><font color='#2864E8'>" + "Belum punya akun? Daftar di sini</font></html>");
        registerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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

            try {
                Pengguna user = penggunaDAO.login(username, password);
                if (user != null) {
                    user.tampilkanInformasi();
                    String roleLabel = (user instanceof Admin) ? "Admin" : "Peminjam";
                    JOptionPane.showMessageDialog(
                        this,
                        "Login berhasil! Selamat datang, " + user.getNama() + " (" + roleLabel + ").",
                        "Login Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Username atau password salah.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Login gagal. Pastikan database CamSpace sudah aktif.\n"
                    + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        registerLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new Registrasi().setVisible(true);
                dispose();
            }
        });

        formPanel.add(welcome);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(subtitle);

        formPanel.add(Box.createVerticalStrut(38));
        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(9));
        formPanel.add(usernameField);

        formPanel.add(Box.createVerticalStrut(22));
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(9));
        formPanel.add(passwordField);

        formPanel.add(Box.createVerticalStrut(35));
        formPanel.add(loginButton);

        formPanel.add(Box.createVerticalStrut(28));
        formPanel.add(registerLabel);

        PanelKanan.add(formPanel);

        mainPanel.add(PanelKiri);
        mainPanel.add(PanelKanan);

        add(mainPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }
}