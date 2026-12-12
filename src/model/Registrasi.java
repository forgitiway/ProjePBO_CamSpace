package model;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import org.mindrot.jbcrypt.BCrypt;

import DatabaseConnection;

public class Registrasi extends JFrame {
    private final Color NAVY = new Color(23, 43, 78);
    private final Color BACKGROUND = new Color(238, 246, 255);
    private final Color BLUE = new Color(40, 100, 232);
    private final Color TEXT = new Color(45, 45, 45);

    private JTextField namaField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField konfirmasiField;

    public Registrasi() {
        setTitle("CamSpace | Registrasi");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        JPanel panelKiri = new JPanel();
        panelKiri.setBackground(NAVY);
        panelKiri.setLayout(new BoxLayout(panelKiri, BoxLayout.Y_AXIS));
        panelKiri.setBorder(new EmptyBorder(120, 50, 80, 50));

        JLabel logo = new JLabel("CAMSPACE");
        logo.setFont(new Font("Arial", Font.BOLD, 40));
        logo.setForeground(Color.WHITE);

        JLabel slogan = new JLabel("<html>Bergabung dan<br>Mulai Berkarya.</html>");
        slogan.setFont(new Font("Arial", Font.BOLD, 34));
        slogan.setForeground(Color.WHITE);

        JLabel description = new JLabel("<html>Buat akun untuk meminjam kamera dan<br>" + "peralatan produksi konten di CamSpace.</html>");
        description.setFont(new Font("Arial", Font.PLAIN, 18));
        description.setForeground(new Color(220, 230, 245));

        panelKiri.add(Box.createVerticalGlue());
        panelKiri.add(logo);
        panelKiri.add(Box.createVerticalStrut(85));
        panelKiri.add(slogan);
        panelKiri.add(Box.createVerticalStrut(25));
        panelKiri.add(description);
        panelKiri.add(Box.createVerticalGlue());

        JPanel panelKanan = new JPanel(new GridBagLayout());
        panelKanan.setBackground(BACKGROUND);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(800, 590));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(35, 45, 35, 45));

        JLabel title = new JLabel("Buat Akun");
        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Daftarkan diri Anda untuk menggunakan CamSpace");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        namaField = buatTextField();
        usernameField = buatTextField();
        passwordField = buatPasswordField();
        konfirmasiField = buatPasswordField();

        JButton registerButton = new JButton("DAFTAR");
        registerButton.setFont(new Font("Arial", Font.BOLD, 15));
        registerButton.setForeground(Color.WHITE);
        registerButton.setBackground(BLUE);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setMaximumSize(new Dimension(480, 43));
        registerButton.setPreferredSize(new Dimension(480, 43));
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> prosesRegistrasi());

        JLabel loginLabel = new JLabel("<html>Sudah punya akun? <font color='#2864E8'>Login di sini</font></html>");
        loginLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new Dashboard().setVisible(true);
                dispose();
            }
        });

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
        formPanel.add(Box.createVerticalStrut(20));

        formPanel.add(registerButton);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(loginLabel);

        panelKanan.add(formPanel);
        mainPanel.add(panelKiri);
        mainPanel.add(panelKanan);
        add(mainPanel);
    }

    private JTextField buatTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(480, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 220)),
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
            BorderFactory.createLineBorder(new Color(210, 215, 220)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void tambahLabel(JPanel panel, String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
    }

    private void prosesRegistrasi() {
        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String konfirmasi = new String(konfirmasiField.getPassword());

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Semua kolom wajib diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 4) {
            JOptionPane.showMessageDialog(
                this,
                "Username minimal 4 karakter.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(
                this,
                "Password minimal 6 karakter.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(
                this,
                "Konfirmasi password tidak cocok.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO users (nama, username, password, role) VALUES (?, ?, ?, 'PEMINJAM')";
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(10));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nama);
            stmt.setString(2, username);
            stmt.setString(3, passwordHash);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Registrasi berhasil! Silakan login menggunakan akun Anda.",
                "Registrasi Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
            new Dashboard().setVisible(true);
            dispose();

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(
                    this,
                    "Username sudah digunakan. Silakan pilih username lain.",
                    "Registrasi Gagal", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Registrasi gagal. Pastikan database CamSpace sudah aktif.\\n"
                    + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}