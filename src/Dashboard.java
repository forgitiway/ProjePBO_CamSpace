import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JFrame {

    private final Pengguna currentUser;
    private final PeralatanDAO peralatanDAO = new PeralatanDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private DefaultTableModel peralatanModel;
    private JTable peralatanTable;
    private DefaultTableModel peminjamanModel;
    private JTable peminjamanTable;

    private JLabel statTotalAlat = new JLabel("0");
    private JLabel statTotalStok = new JLabel("0");
    private JLabel statTotalPinjam = new JLabel("0");

    private JButton btnNavPeralatan;
    private JButton btnNavPeminjaman;

    private final Map<Integer, Integer> keranjang = new LinkedHashMap<>();
    private final Map<Integer, String> keranjangNama = new LinkedHashMap<>();
    private JButton btnPinjam;

    // Preview panel components
    private JLabel previewImageLabel;
    private JLabel previewNamaLabel;
    private JLabel previewMetaLabel;
    private JTextArea previewDeskripsiArea;

    public Dashboard() {
        this(new Peminjam(0, "Tamu", "guest", ""));
    }

    public Dashboard(Pengguna user) {
        this.currentUser = user;
        boolean isAdmin = (user instanceof Admin);

        setTitle("CamSpace | Dashboard");
        setSize(1220, 760);
        setMinimumSize(new Dimension(960, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);

        // ==================== SIDEBAR ====================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(240, 760));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 20, 28, 20));

        JPanel logoBox = Theme.createLogoBox(95, 95);

        JPanel userCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SIDEBAR_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        userCard.setOpaque(false);
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNama = new JLabel(user.getNama());
        lblNama.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        lblNama.setForeground(Color.WHITE);

        JLabel lblRole = new JLabel(isAdmin ? "Administrator" : "Peminjam Aktif");
        lblRole.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        lblRole.setForeground(new Color(147, 197, 253));

        userCard.add(lblNama);
        userCard.add(Box.createVerticalStrut(3));
        userCard.add(lblRole);

        btnNavPeralatan = buatSidebarButton("Daftar Peralatan", true);
        btnNavPeminjaman = buatSidebarButton("Data Peminjaman", false);
        JButton btnLogout = Theme.createButton("Logout", Theme.DANGER, Color.WHITE);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnNavPeralatan.addActionListener(e -> {
            setActiveNav(true);
            loadPeralatan("", "Semua");
            cardLayout.show(contentPanel, "PERALATAN");
        });
        btnNavPeminjaman.addActionListener(e -> {
            setActiveNav(false);
            loadPeminjaman();
            cardLayout.show(contentPanel, "PEMINJAMAN");
        });
        btnLogout.addActionListener(e -> {
            new Login().setVisible(true);
            dispose();
        });

        sidebar.add(logoBox);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(userCard);
        sidebar.add(Box.createVerticalStrut(28));
        sidebar.add(btnNavPeralatan);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnNavPeminjaman);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        // ==================== MAIN CONTENT ====================
        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.add(buatPanelPeralatan(isAdmin), "PERALATAN");
        contentPanel.add(buatPanelPeminjaman(isAdmin), "PEMINJAMAN");

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        add(root);

        loadPeralatan("", "Semua");
        loadPeminjaman();
    }

    private JButton buatSidebarButton(String text, boolean active) {
        JButton btn = Theme.createButton(text, active ? Theme.BLUE : Theme.SIDEBAR_CARD, Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void setActiveNav(boolean isPeralatan) {
        btnNavPeralatan.setBackground(isPeralatan ? Theme.BLUE : Theme.SIDEBAR_CARD);
        btnNavPeminjaman.setBackground(isPeralatan ? Theme.SIDEBAR_CARD : Theme.BLUE);
    }

    private JPanel buatStatBar() {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        row.add(buatStatCard("Jenis Peralatan", statTotalAlat, Theme.BLUE));
        row.add(buatStatCard("Unit Tersedia", statTotalStok, Theme.SUCCESS));
        row.add(buatStatCard("Transaksi Peminjaman", statTotalPinjam, Theme.WARNING));
        return row;
    }

    private JPanel buatStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = Theme.createRoundedCard(14);
        card.setLayout(new BorderLayout(12, 4));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setPreferredSize(new Dimension(5, 0));

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(label);
        title.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        title.setForeground(Theme.MUTED);

        valueLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 22));
        valueLabel.setForeground(Theme.NAVY);

        textWrap.add(title);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(valueLabel);

        card.add(stripe, BorderLayout.WEST);
        card.add(textWrap, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelPeralatan(boolean isAdmin) {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header + KPI
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Katalog Peralatan CamSpace");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        title.setForeground(Theme.NAVY);

        JLabel subtitle = new JLabel("Klik baris peralatan untuk melihat gambar dan detail lengkapnya");
        subtitle.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        topSection.add(titleBox, BorderLayout.NORTH);
        topSection.add(buatStatBar(), BorderLayout.CENTER);

        // Center Area: Table Card (Left) + Preview Card (Right)
        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);

        JPanel tableCard = Theme.createRoundedCard(16);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Responsive Search Bar using GridBagLayout (never overlaps!)
        JPanel filterBar = new JPanel(new GridBagLayout());
        filterBar.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField searchField = new JTextField();
        searchField.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(160, 36));
        searchField.setMinimumSize(new Dimension(100, 36));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(4, 10, 4, 10)
        ));

        String[] jenisList = {"Semua", "Kamera", "Lensa", "Tripod", "AKSESORIS"};
        JComboBox<String> filterJenis = new JComboBox<>(jenisList);
        filterJenis.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        filterJenis.setPreferredSize(new Dimension(120, 36));
        filterJenis.setBackground(Color.WHITE);

        JButton btnCari = Theme.createButton("Cari", Theme.BLUE, Color.WHITE);
        JButton btnRefresh = Theme.createButton("Reset", new Color(226, 232, 240), Theme.TEXT);

        btnCari.addActionListener(e -> loadPeralatan(searchField.getText().trim(), (String) filterJenis.getSelectedItem()));
        searchField.addActionListener(e -> btnCari.doClick());
        filterJenis.addActionListener(e -> loadPeralatan(searchField.getText().trim(), (String) filterJenis.getSelectedItem()));
        btnRefresh.addActionListener(e -> {
            searchField.setText("");
            filterJenis.setSelectedIndex(0);
            loadPeralatan("", "Semua");
        });

        gbc.gridx = 0; gbc.weightx = 1.0;
        filterBar.add(searchField, gbc);

        gbc.gridx = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filterBar.add(filterJenis, gbc);

        gbc.gridx = 2;
        filterBar.add(btnCari, gbc);

        gbc.gridx = 3; gbc.insets = new Insets(0, 0, 0, 0);
        filterBar.add(btnRefresh, gbc);

        peralatanModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Peralatan", "Jenis", "Stok", "Kondisi", "Deskripsi"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        peralatanTable = new JTable(peralatanModel);
        Theme.styleTable(peralatanTable);
        peralatanTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        peralatanTable.getColumnModel().getColumn(0).setMaxWidth(55);
        peralatanTable.getColumnModel().getColumn(3).setPreferredWidth(55);
        peralatanTable.getColumnModel().getColumn(3).setMaxWidth(65);
        peralatanTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        peralatanTable.getColumnModel().getColumn(4).setMaxWidth(95);

        peralatanTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updatePreviewPanel();
            }
        });

        JScrollPane scroll = new JScrollPane(peralatanTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        // Bottom Action Bar inside tableCard (never collides with search!)
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setOpaque(false);
        if (isAdmin) {
            JButton btnUpdateStok = Theme.createButton("Update Stok Terpilih", Theme.BLUE, Color.WHITE);
            btnUpdateStok.addActionListener(e -> prosesUpdateStok());
            actionBar.add(btnUpdateStok);
        } else {
            JButton btnTambah = Theme.createButton("+ Keranjang", new Color(226, 232, 240), Theme.TEXT);
            btnTambah.addActionListener(e -> tambahKeKeranjang());
            btnPinjam = Theme.createButton("Ajukan Peminjaman", Theme.BLUE, Color.WHITE);
            btnPinjam.addActionListener(e -> prosesAjukanPeminjaman());
            actionBar.add(btnTambah);
            actionBar.add(btnPinjam);
        }

        tableCard.add(filterBar, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(actionBar, BorderLayout.SOUTH);

        // Right Preview Card (Image + Full Detail)
        JPanel previewCard = buatPreviewCard();

        centerSplit.add(tableCard, BorderLayout.CENTER);
        centerSplit.add(previewCard, BorderLayout.EAST);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(centerSplit, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPreviewCard() {
        JPanel card = Theme.createRoundedCard(16);
        card.setPreferredSize(new Dimension(260, 0));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("Detail Peralatan");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 15));
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel imgBox = new JPanel(new BorderLayout());
        imgBox.setBackground(Theme.ROW_ALT);
        imgBox.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        imgBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));
        imgBox.setPreferredSize(new Dimension(224, 175));
        imgBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        previewImageLabel = new JLabel("Pilih barang", SwingConstants.CENTER);
        previewImageLabel.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        previewImageLabel.setForeground(Theme.MUTED);
        imgBox.add(previewImageLabel, BorderLayout.CENTER);

        previewNamaLabel = new JLabel("Belum ada dipilih");
        previewNamaLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 15));
        previewNamaLabel.setForeground(Theme.NAVY);
        previewNamaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        previewMetaLabel = new JLabel("-");
        previewMetaLabel.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        previewMetaLabel.setForeground(Theme.BLUE);
        previewMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        previewDeskripsiArea = new JTextArea("Klik salah satu baris peralatan pada tabel untuk melihat foto dan deskripsi lengkapnya.");
        previewDeskripsiArea.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        previewDeskripsiArea.setForeground(Theme.MUTED);
        previewDeskripsiArea.setLineWrap(true);
        previewDeskripsiArea.setWrapStyleWord(true);
        previewDeskripsiArea.setEditable(false);
        previewDeskripsiArea.setOpaque(false);
        previewDeskripsiArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(imgBox);
        card.add(Box.createVerticalStrut(14));
        card.add(previewNamaLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(previewMetaLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(previewDeskripsiArea);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private void updatePreviewPanel() {
        int row = peralatanTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        int id = (int) peralatanModel.getValueAt(row, 0);
        String nama = String.valueOf(peralatanModel.getValueAt(row, 1));
        String jenis = String.valueOf(peralatanModel.getValueAt(row, 2));
        int stok = (int) peralatanModel.getValueAt(row, 3);
        String kondisi = String.valueOf(peralatanModel.getValueAt(row, 4));
        String deskripsi = String.valueOf(peralatanModel.getValueAt(row, 5));

        previewNamaLabel.setText(nama);
        previewMetaLabel.setText(jenis + "  |  Stok: " + stok + "  |  " + kondisi);
        previewDeskripsiArea.setText(deskripsi);

        ImageIcon icon = cariGambarPeralatan(id, jenis);
        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(170, 145, Image.SCALE_SMOOTH);
            previewImageLabel.setIcon(new ImageIcon(scaled));
            previewImageLabel.setText("");
        } else {
            previewImageLabel.setIcon(null);
            previewImageLabel.setText("Belum ada gambar (" + jenis.toLowerCase() + ".png)");
        }
    }

    private ImageIcon cariGambarPeralatan(int id, String jenis) {
        String[] candidates = {
            "assets/peralatan_" + id + ".png",
            "assets/peralatan_" + id + ".jpg",
            "assets/" + jenis.toLowerCase() + ".png",
            "assets/" + jenis.toLowerCase() + ".jpg"
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                return new ImageIcon(path);
            }
        }
        return null;
    }

    private JPanel buatPanelPeminjaman(boolean isAdmin) {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(isAdmin ? "Kelola Pengajuan Peminjaman" : "Riwayat Peminjaman Saya");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        title.setForeground(Theme.NAVY);

        JLabel subtitle = new JLabel(isAdmin
                ? "Setujui atau tolak pengajuan peminjaman peralatan dari pengguna"
                : "Pantau status pengajuan peminjaman peralatan Anda");
        subtitle.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        JButton btnRefresh = Theme.createButton("Refresh", new Color(226, 232, 240), Theme.TEXT);
        btnRefresh.addActionListener(e -> loadPeminjaman());
        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        JPanel tableCard = Theme.createRoundedCard(16);
        tableCard.setLayout(new BorderLayout(0, 14));
        tableCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        peminjamanModel = new DefaultTableModel(
            new Object[]{"ID Peminjaman", "ID Peminjam", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        peminjamanTable = new JTable(peminjamanModel);
        Theme.styleTable(peminjamanTable);

        peminjamanTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 12));
                String status = value != null ? value.toString() : "";
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_ALT);
                }
                if ("DISETUJUI".equalsIgnoreCase(status)) {
                    lbl.setForeground(Theme.SUCCESS);
                } else if ("DITOLAK".equalsIgnoreCase(status)) {
                    lbl.setForeground(Theme.DANGER);
                } else if ("MENUNGGU".equalsIgnoreCase(status)) {
                    lbl.setForeground(Theme.WARNING);
                } else {
                    lbl.setForeground(Theme.BLUE);
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(peminjamanTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(scroll, BorderLayout.CENTER);

        if (isAdmin) {
            JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actionBar.setOpaque(false);
            JButton btnSetujui = Theme.createButton("Setujui Peminjaman", Theme.SUCCESS, Color.WHITE);
            btnSetujui.addActionListener(e -> prosesPersetujuan(true));

            JButton btnTolak = Theme.createButton("Tolak Peminjaman", Theme.DANGER, Color.WHITE);
            btnTolak.addActionListener(e -> prosesPersetujuan(false));

            actionBar.add(btnSetujui);
            actionBar.add(btnTolak);
            tableCard.add(actionBar, BorderLayout.SOUTH);
        }

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void loadPeralatan(String keyword, String jenisFilter) {
        try {
            peralatanModel.setRowCount(0);
            List<Peralatan> items = keyword.isEmpty()
                    ? peralatanDAO.findAll()
                    : peralatanDAO.searchByNama(keyword);
            int totalJenis = 0;
            int totalStok = 0;
            for (Peralatan p : items) {
                if ("Semua".equalsIgnoreCase(jenisFilter) || p.getJenis().equalsIgnoreCase(jenisFilter)) {
                    peralatanModel.addRow(new Object[]{
                        p.getId(), p.getNama(), p.getJenis(), p.getStok(), p.getKondisi(), p.getDeskripsi()
                    });
                    totalJenis++;
                    totalStok += p.getStok();
                }
            }
            statTotalAlat.setText(String.valueOf(totalJenis));
            statTotalStok.setText(String.valueOf(totalStok));
            if (peralatanModel.getRowCount() > 0) {
                peralatanTable.setRowSelectionInterval(0, 0);
                updatePreviewPanel();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat peralatan: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPeminjaman() {
        try {
            peminjamanModel.setRowCount(0);
            List<Peminjaman> list = (currentUser instanceof Admin)
                    ? peminjamanDAO.findAll()
                    : peminjamanDAO.findByUser(currentUser.getIdPengguna());
            for (Peminjaman pm : list) {
                peminjamanModel.addRow(new Object[]{
                    pm.getIdPeminjaman(), pm.getIdPeminjam(), pm.getStatus()
                });
            }
            statTotalPinjam.setText(String.valueOf(list.size()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat peminjaman: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesUpdateStok() {
        int row = peralatanTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih peralatan terlebih dahulu.");
            return;
        }
        int idPeralatan = (int) peralatanModel.getValueAt(row, 0);
        String nama = (String) peralatanModel.getValueAt(row, 1);
        String input = JOptionPane.showInputDialog(this, "Masukkan stok baru untuk " + nama + ":");
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            int stokBaru = Integer.parseInt(input.trim());
            if (stokBaru < 0) {
                JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif.");
                return;
            }
            if (peralatanDAO.updateStok(idPeralatan, stokBaru)) {
                loadPeralatan("", "Semua");
                JOptionPane.showMessageDialog(this, "Stok berhasil diperbarui.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Masukkan angka yang valid.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update stok: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTombolKeranjang() {
        if (btnPinjam != null) {
            if (keranjang.isEmpty()) {
                btnPinjam.setText("Ajukan Peminjaman");
            } else {
                btnPinjam.setText("Ajukan Peminjaman (" + keranjang.size() + " barang)");
            }
        }
    }

    private void tambahKeKeranjang() {
        int[] rows = peralatanTable.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Pilih peralatan terlebih dahulu (bisa tahan Ctrl untuk pilih banyak).");
            return;
        }

        for (int row : rows) {
            int idPeralatan = (int) peralatanModel.getValueAt(row, 0);
            String nama = (String) peralatanModel.getValueAt(row, 1);
            int stok = (int) peralatanModel.getValueAt(row, 3);

            if (stok <= 0) {
                JOptionPane.showMessageDialog(this, "Stok " + nama + " sedang habis.");
                continue;
            }

            String input = JOptionPane.showInputDialog(
                this,
                "Masukkan jumlah untuk " + nama + " (Stok: " + stok + "):",
                "1"
            );
            if (input == null) {
                return;
            }
            try {
                int jumlah = Integer.parseInt(input.trim());
                int totalSekarang = keranjang.getOrDefault(idPeralatan, 0) + jumlah;
                if (jumlah <= 0 || totalSekarang > stok) {
                    JOptionPane.showMessageDialog(this, "Jumlah total untuk " + nama + " harus antara 1 dan " + stok + ".");
                    return;
                }
                keranjang.put(idPeralatan, totalSekarang);
                keranjangNama.put(idPeralatan, nama);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Masukkan angka yang valid.");
                return;
            }
        }
        updateTombolKeranjang();
    }

    private void prosesAjukanPeminjaman() {
        if (keranjang.isEmpty()) {
            int[] rows = peralatanTable.getSelectedRows();
            if (rows.length == 0) {
                JOptionPane.showMessageDialog(this, "Pilih peralatan atau klik '+ Keranjang' untuk memilih beberapa barang.");
                return;
            }
            for (int row : rows) {
                int idPeralatan = (int) peralatanModel.getValueAt(row, 0);
                String nama = (String) peralatanModel.getValueAt(row, 1);
                int stok = (int) peralatanModel.getValueAt(row, 3);
                if (stok <= 0) {
                    JOptionPane.showMessageDialog(this, "Stok " + nama + " sedang habis.");
                    return;
                }
                keranjang.put(idPeralatan, 1);
                keranjangNama.put(idPeralatan, nama);
            }
            updateTombolKeranjang();
        }

        JDialog dialog = new JDialog(this, "Ajukan Peminjaman", true);
        dialog.setSize(460, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel header = new JLabel("Ringkasan Barang Dipinjam (" + keranjang.size() + " jenis)");
        header.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 16));
        header.setForeground(Theme.NAVY);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Map.Entry<Integer, Integer> entry : keranjang.entrySet()) {
            String nama = keranjangNama.getOrDefault(entry.getKey(), "ID " + entry.getKey());
            listModel.addElement("• " + nama + "  —  " + entry.getValue() + " unit");
        }
        JList<String> itemList = new JList<>(listModel);
        itemList.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        JScrollPane listScroll = new JScrollPane(itemList);
        listScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        listScroll.setPreferredSize(new Dimension(400, 110));
        listScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField tglPinjamField = buatDialogField(LocalDate.now().toString());
        JTextField tglKembaliField = buatDialogField(LocalDate.now().plusDays(2).toString());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnKosongkan = Theme.createButton("Kosongkan", Theme.DANGER, Color.WHITE);
        JButton btnBatal = Theme.createButton("Batal", new Color(226, 232, 240), Theme.TEXT);
        JButton btnKirim = Theme.createButton("Kirim Pengajuan", Theme.BLUE, Color.WHITE);

        btnKosongkan.addActionListener(e -> {
            keranjang.clear();
            keranjangNama.clear();
            updateTombolKeranjang();
            dialog.dispose();
        });
        btnBatal.addActionListener(e -> dialog.dispose());
        btnKirim.addActionListener(e -> {
            try {
                peminjamanDAO.ajukanPeminjaman(
                        currentUser.getIdPengguna(),
                        tglPinjamField.getText().trim(),
                        tglKembaliField.getText().trim(),
                        new LinkedHashMap<>(keranjang)
                );
                keranjang.clear();
                keranjangNama.clear();
                updateTombolKeranjang();
                loadPeminjaman();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Pengajuan peminjaman berhasil dikirim (Status: MENUNGGU).");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mengajukan peminjaman: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRow.add(btnKosongkan);
        btnRow.add(btnBatal);
        btnRow.add(btnKirim);

        body.add(header);
        body.add(Box.createVerticalStrut(10));
        body.add(listScroll);
        body.add(Box.createVerticalStrut(12));
        body.add(buatDialogLabel("Tanggal Pinjam (YYYY-MM-DD)"));
        body.add(tglPinjamField);
        body.add(Box.createVerticalStrut(10));
        body.add(buatDialogLabel("Tanggal Rencana Kembali (YYYY-MM-DD)"));
        body.add(tglKembaliField);
        body.add(Box.createVerticalStrut(18));
        body.add(btnRow);

        dialog.add(body);
        dialog.getRootPane().setDefaultButton(btnKirim);
        dialog.setVisible(true);
    }

    private JLabel buatDialogLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 12));
        lbl.setForeground(Theme.MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField buatDialogField(String initial) {
        JTextField tf = new JTextField(initial);
        tf.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(4, 10, 4, 10)
        ));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private void prosesPersetujuan(boolean setujui) {
        int row = peminjamanTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data peminjaman terlebih dahulu.");
            return;
        }
        int idPeminjaman = (int) peminjamanModel.getValueAt(row, 0);
        try {
            boolean ok = setujui
                    ? peminjamanDAO.setujuiPeminjaman(idPeminjaman)
                    : peminjamanDAO.tolakPeminjaman(idPeminjaman);
            if (ok) {
                loadPeminjaman();
                loadPeralatan("", "Semua");
                JOptionPane.showMessageDialog(this,
                        setujui ? "Peminjaman disetujui dan stok diperbarui." : "Peminjaman ditolak.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Tidak dapat memproses peminjaman (pastikan status masih MENUNGGU dan stok mencukupi).");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}