import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Registrasi extends JFrame {
    private JTextField namaField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField konfirmasiField;
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public Registrasi() {
        setTitle("CamSpace | Registrasi");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        JPanel panelKiri = new JPanel();
        panelKiri.setBackground(Theme.NAVY);
        panelKiri.setLayout(new BoxLayout(panelKiri, BoxLayout.Y_AXIS));
        panelKiri.setBorder(new EmptyBorder(100, 50, 80, 50));

        JPanel logoBox = Theme.createLogoBox(110, 110);

        JLabel slogan1 = new JLabel("Bergabung dan");
        slogan1.setFont(new Font("Arial", Font.BOLD, 34));
        slogan1.setForeground(Color.WHITE);
        slogan1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel slogan2 = new JLabel("Mulai Berkarya.");
        slogan2.setFont(new Font("Arial", Font.BOLD, 34));
        slogan2.setForeground(Color.WHITE);
        slogan2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc1 = new JLabel("Buat akun untuk meminjam kamera dan");
        desc1.setFont(new Font("Arial", Font.PLAIN, 18));
        desc1.setForeground(Theme.SUBTITLE_LIGHT);
        desc1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc2 = new JLabel("peralatan produksi konten di CamSpace.");
        desc2.setFont(new Font("Arial", Font.PLAIN, 18));
        desc2.setForeground(Theme.SUBTITLE_LIGHT);
        desc2.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelKiri.add(Box.createVerticalGlue());
        panelKiri.add(logoBox);
        panelKiri.add(Box.createVerticalStrut(45));
        panelKiri.add(slogan1);
        panelKiri.add(slogan2);
        panelKiri.add(Box.createVerticalStrut(25));
        panelKiri.add(desc1);
        panelKiri.add(desc2);
        panelKiri.add(Box.createVerticalGlue());

        JPanel panelKanan = new JPanel(new GridBagLayout());
        panelKanan.setBackground(Theme.BACKGROUND);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(800, 590));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(35, 45, 35, 45));

        JLabel title = new JLabel("Buat Akun");
        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Daftarkan diri Anda untuk menggunakan CamSpace");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        namaField = buatTextField();
        usernameField = buatTextField();
        passwordField = buatPasswordField();
        konfirmasiField = buatPasswordField();

        JCheckBox lihatPassword = new JCheckBox("Lihat Password");
        lihatPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        lihatPassword.setForeground(Theme.MUTED);
        lihatPassword.setBackground(Color.WHITE);
        lihatPassword.setFocusPainted(false);
        lihatPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lihatPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Simpan karakter penyamaran password
        char echoPassword = passwordField.getEchoChar();
        char echoKonfirmasi = konfirmasiField.getEchoChar();

        lihatPassword.addActionListener(e -> {
            if (lihatPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
                konfirmasiField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(echoPassword);
                konfirmasiField.setEchoChar(echoKonfirmasi);
            }
        });

        JButton registerButton = new JButton("DAFTAR");
        registerButton.setFont(new Font("Arial", Font.BOLD, 15));
        registerButton.setForeground(Color.WHITE);
        registerButton.setBackground(Theme.BLUE);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setMaximumSize(new Dimension(480, 43));
        registerButton.setPreferredSize(new Dimension(480, 43));
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> prosesRegistrasi());

        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        loginRow.setBackground(Color.WHITE);
        loginRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginRow.setMaximumSize(new Dimension(480, 30));

        JLabel tanyaLabel = new JLabel("Sudah punya akun?");
        tanyaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tanyaLabel.setForeground(Theme.TEXT);

        JLabel loginLabel = new JLabel("Login di sini");
        loginLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginLabel.setForeground(Theme.BLUE);
        loginLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new Login().setVisible(true);
                dispose();
            }
        });

        loginRow.add(tanyaLabel);
        loginRow.add(loginLabel);

        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(subtitle);
        formPanel.add(Box.createVerticalStrut(25));

        tambahLabel(formPanel, "Nama Lengkap");
        formPanel.add(namaField);
        formPanel.add(Box.createVerticalStrut(12));

        tambahLabel(formPanel, "Username");
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(12));

        tambahLabel(formPanel, "Password");
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(12));

        tambahLabel(formPanel, "Konfirmasi Password");
        formPanel.add(konfirmasiField);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(lihatPassword);
        formPanel.add(Box.createVerticalStrut(15));

        formPanel.add(registerButton);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(loginRow);

        panelKanan.add(formPanel);
        mainPanel.add(panelKiri);
        mainPanel.add(panelKanan);
        add(mainPanel);
        getRootPane().setDefaultButton(registerButton);
    }

    private JTextField buatTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(480, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField buatPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(480, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void tambahLabel(JPanel panel, String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
    }

    
private void prosesRegistrasi() {
    String nama = namaField.getText().trim();
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());
    String konfirmasi = new String(konfirmasiField.getPassword());

    // Validasi kolom kosong
    if (nama.isEmpty() || username.isEmpty()
            || password.isEmpty() || konfirmasi.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Semua kolom wajib diisi.",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // Validasi nama lengkap tidak boleh sama dengan username
    if (nama.equalsIgnoreCase(username)) {
        JOptionPane.showMessageDialog(
            this,
            "Nama lengkap tidak boleh sama dengan username.",
            "Registrasi Gagal",
            JOptionPane.WARNING_MESSAGE
        );
        usernameField.requestFocusInWindow();
        return;
    }

    // Validasi username
    if (username.length() < 4) {
        JOptionPane.showMessageDialog(
            this,
            "Username minimal 4 karakter.",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        usernameField.requestFocusInWindow();
        return;
    }

    // Validasi password
    if (password.length() < 6) {
        JOptionPane.showMessageDialog(
            this,
            "Password minimal 6 karakter.",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        passwordField.requestFocusInWindow();
        return;
    }

    // Validasi konfirmasi password
    if (!password.equals(konfirmasi)) {
        JOptionPane.showMessageDialog(
            this,
            "Konfirmasi password tidak cocok.",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        konfirmasiField.requestFocusInWindow();
        return;
    }

    // Proses penyimpanan akun
    try {
        penggunaDAO.register(nama, username, password);

        JOptionPane.showMessageDialog(
            this,
            "Registrasi berhasil! Silakan login menggunakan akun Anda.",
            "Registrasi Berhasil",
            JOptionPane.INFORMATION_MESSAGE
        );

        new Login().setVisible(true);
        dispose();

    } catch (SQLException ex) {
        if (ex.getErrorCode() == 1062) {
            JOptionPane.showMessageDialog(
                this,
                "Username sudah digunakan. Silakan pilih username lain.",
                "Registrasi Gagal",
                JOptionPane.WARNING_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Registrasi gagal. Pastikan database CamSpace sudah aktif.\n"
                + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

}