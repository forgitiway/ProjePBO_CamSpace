import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JFrame {

    private final Pengguna currentUser;
    private final PeralatanDAO peralatanDAO = new PeralatanDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    private final PengembalianDAO pengembalianDAO = new PengembalianDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private DefaultTableModel peralatanModel;
    private JTable peralatanTable;
    private DefaultTableModel peminjamanModel;
    private JTable peminjamanTable;

    private DefaultTableModel pengembalianModel;
    private JTable pengembalianTable;

    private JButton btnNavPengembalian;

    private JLabel statTotalAlat = new JLabel("0");
    private JLabel statTotalStok = new JLabel("0");
    private JLabel statTotalPinjam = new JLabel("0");

    private JButton btnNavPeralatan;
    private JButton btnNavPeminjaman;

    private final Map<Integer, Integer> keranjang = new LinkedHashMap<>();
    private final Map<Integer, String> keranjangNama = new LinkedHashMap<>();
    private final Map<Integer, Integer> keranjangStok = new LinkedHashMap<>();

    private LocalDate tanggalPinjamTerpilih = LocalDate.now();
    private LocalDate tanggalKembaliTerpilih = LocalDate.now().plusDays(2);

    private JButton btnPinjam;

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
        btnNavPengembalian = buatSidebarButton("Data Pengembalian", false);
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
        btnNavPengembalian.addActionListener(e -> {
            setActiveNavPengembalian();
            loadPengembalian();
            cardLayout.show(contentPanel, "PENGEMBALIAN");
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
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnNavPengembalian);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        // ==================== MAIN CONTENT ====================
        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.add(buatPanelPeralatan(isAdmin), "PERALATAN");
        contentPanel.add(buatPanelPeminjaman(isAdmin), "PEMINJAMAN");
        contentPanel.add(buatPanelPengembalian(isAdmin), "PENGEMBALIAN");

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
        btnNavPengembalian.setBackground(Theme.SIDEBAR_CARD);
    }

    private void setActiveNavPengembalian() {
        btnNavPeralatan.setBackground(Theme.SIDEBAR_CARD);
        btnNavPeminjaman.setBackground(Theme.SIDEBAR_CARD);
        btnNavPengembalian.setBackground(Theme.BLUE);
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
            "assets/peralatan_" + id + ".jpeg",
            "../assets/peralatan_" + id + ".png",
            "../assets/peralatan_" + id + ".jpg"
        };
        for (String path : candidates) {
            File file = new File(path);
            System.out.println("Mencari gambar: " + file.getAbsolutePath());
            if (file.exists() && file.isFile()) {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                if (icon.getIconWidth() > 0) {
                    System.out.println("Gambar ditemukan: " + path);
                    return icon;
                }
            }
        }
        System.out.println("Gambar ID " + id + " tidak ditemukan!");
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

    private JPanel buatPanelPengembalian(boolean isAdmin) {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // HEADER
        JLabel title = new JLabel("Data Pengembalian");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 22));
        title.setForeground(Theme.NAVY);

        JLabel subtitle = new JLabel( isAdmin
                        ? "Kelola pengajuan pengembalian peralatan."
                        : "Riwayat pengembalian peralatan kamu."
        );
        subtitle.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        subtitle.setForeground(Theme.MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        // TABEL PENGEMBALIAN
        String[] kolom = { "ID Pengembalian", "ID Peminjaman", "Tanggal Kembali", "Catatan","Status"};
        pengembalianModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        pengembalianTable = new JTable(pengembalianModel);
        pengembalianTable.setRowHeight(35);
        pengembalianTable.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 12));
        pengembalianTable.getTableHeader().setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 12));
        pengembalianTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(pengembalianTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        content.add(scroll, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        topPanel.add(header, BorderLayout.CENTER);

        // Tombol hanya ditampilkan untuk peminjam
        if (!isAdmin) {
            JButton btnAjukan = Theme.createButton(
                    " + Ajukan Pengembalian ",
                    Theme.BLUE,
                    Color.WHITE
            );
            btnAjukan.addActionListener(e -> prosesAjukanPengembalian());
            topPanel.add(btnAjukan, BorderLayout.EAST);
        }
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void loadPeralatan(String keyword, String jenisFilter) {
        try {
            peralatanModel.setRowCount(0);
            List<Peralatan> items = keyword.isEmpty()
                    ? peralatanDAO.findAll()
                    : peralatanDAO.searchByNama(keyword);
            System.out.println("=== CEK STOK PERALATAN ===");
        for (Peralatan p : items) {
            System.out.println(
                "ID: " + p.getId()
                + " | Nama: " + p.getNama()
                + " | Jenis: " + p.getJenis()
                + " | Stok: " + p.getStok()
            );
        }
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
            JOptionPane.showMessageDialog(this, "Gagal memuat peralatan: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Gagal memuat peminjaman: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void loadPengembalian() {
        pengembalianModel.setRowCount(0);
        try {
            List<Pengembalian> list = (currentUser instanceof Admin)
                    ? pengembalianDAO.findAll()
                    : pengembalianDAO.findByUser(currentUser.getIdPengguna());
            for (Pengembalian pg : list) {
                pengembalianModel.addRow(new Object[]{
                    pg.getIdPengembalian(),
                    pg.getIdPeminjaman(),
                    pg.getTanggalKembali(),
                    pg.getCatatan(),
                    pg.getStatusPengembalian()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data pengembalian: " + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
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
            JOptionPane.showMessageDialog(this, "Pilih peralatan terlebih dahulu.");
            return;
        }

        for (int row : rows) {
            int idPeralatan = (int) peralatanModel.getValueAt(row, 0);
            String nama = String.valueOf(peralatanModel.getValueAt(row, 1));
            int stok = (int) peralatanModel.getValueAt(row, 3);

            // Cek jumlah barang yang sudah ada di keranjang
            int jumlahDiKeranjang = keranjang.getOrDefault(idPeralatan, 0);

            // Hitung sisa stok yang masih boleh dipilih
            int sisaStok = stok - jumlahDiKeranjang;

            if (sisaStok <= 0) {
                JOptionPane.showMessageDialog(this, "Stok " + nama + " sudah mencapai batas maksimal.");
                continue;
            }

            JSpinner spinnerJumlah = new JSpinner(new SpinnerNumberModel(1, 1, sisaStok, 1));

            JPanel panelInput = new JPanel(new GridLayout(0, 1, 5, 5));
            panelInput.add(new JLabel("Nama: " + nama));
            panelInput.add(new JLabel("Stok tersedia: " + stok));
            panelInput.add(new JLabel("Sudah di keranjang: " + jumlahDiKeranjang));
            panelInput.add(new JLabel("Maksimal tambahan: " + sisaStok));
            panelInput.add(new JLabel("Jumlah yang ingin dipinjam:"));
            panelInput.add(spinnerJumlah);

            int hasil = JOptionPane.showConfirmDialog(
                    this,
                    panelInput,
                    "Pilih Jumlah Peminjaman",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return;
            }

            int jumlah = (int) spinnerJumlah.getValue();

            keranjang.put(idPeralatan, jumlahDiKeranjang + jumlah);
            keranjangNama.put(idPeralatan, nama);
            keranjangStok.put(idPeralatan, stok);
        }
        updateTombolKeranjang();
    }

        private LocalDate tampilkanKalender(
            LocalDate tanggalAwal,
            LocalDate tanggalMinimum) {

        final LocalDate[] tanggalTerpilih = {tanggalAwal};
        final YearMonth[] bulanAktif = {
            YearMonth.from(tanggalAwal)
        };

        JDialog kalender = new JDialog(this,"Pilih Tanggal", true);

        kalender.setSize(340, 340);
        kalender.setLocationRelativeTo(this);
        kalender.setResizable(false);

        JPanel utama = new JPanel(new BorderLayout(8, 8));
        utama.setBackground(Color.WHITE);
        utama.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        JButton btnSebelumnya = new JButton("<");
        JButton btnBerikutnya = new JButton(">");

        JLabel lblBulan = new JLabel("", SwingConstants.CENTER);
        lblBulan.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 16));
        lblBulan.setForeground(Theme.NAVY);

        header.add(btnSebelumnya, BorderLayout.WEST);
        header.add(lblBulan, BorderLayout.CENTER);
        header.add(btnBerikutnya, BorderLayout.EAST);

        JPanel panelKalender = new JPanel(new GridLayout(0, 7, 3, 3));
        panelKalender.setPreferredSize(new Dimension(300, 220));
        panelKalender.setBackground(Color.WHITE);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBawah.setOpaque(false);

        JButton btnBatal = Theme.createButton("Batal", new Color(226, 232, 240), Theme.TEXT);

        btnBatal.addActionListener(e -> kalender.dispose());
        panelBawah.add(btnBatal);

        Runnable tampilkanBulan = () -> {
            panelKalender.removeAll();

            lblBulan.setText(
                    bulanAktif[0].getMonth().getDisplayName(
                            TextStyle.FULL,
                            new Locale ("id", "ID")
                    ) + " " + bulanAktif[0].getYear()
            );

            String[] namaHari = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};

            for (String hari : namaHari) {
                JLabel lblHari = new JLabel(hari, SwingConstants.CENTER);
                lblHari.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 11));
                lblHari.setForeground(Theme.MUTED);
                panelKalender.add(lblHari);
            }

            LocalDate tanggalPertama = bulanAktif[0].atDay(1);
            int hariPertama = tanggalPertama.getDayOfWeek().getValue() % 7;
            for (int i = 0; i < hariPertama; i++) {
                panelKalender.add(new JLabel(""));
            }
            for (int hari = 1; hari <= bulanAktif[0].lengthOfMonth(); hari++) {
                LocalDate tanggal = bulanAktif[0].atDay(hari);

                JButton btnTanggal = new JButton();
                btnTanggal.setText(Integer.toString(hari));
                btnTanggal.setFont(new Font("Arial", Font.PLAIN, 13));
                btnTanggal.setHorizontalAlignment(SwingConstants.CENTER);
                btnTanggal.setMargin(new Insets(0, 0, 0, 0));
                btnTanggal.setPreferredSize(new Dimension(38, 32));
                btnTanggal.setMinimumSize(new Dimension(38, 32));
                btnTanggal.setFocusPainted(false);
                boolean tanggalTidakValid = tanggal.isBefore(tanggalMinimum);

                btnTanggal.setEnabled(!tanggalTidakValid);

                if (tanggalTidakValid) {
                    btnTanggal.setForeground(Color.LIGHT_GRAY);
                } else if (tanggal.equals(tanggalTerpilih[0])) {
                    btnTanggal.setBackground(Theme.BLUE);
                    btnTanggal.setForeground(Color.WHITE);
                } else {
                    btnTanggal.setBackground(Color.WHITE);
                    btnTanggal.setForeground(Theme.TEXT);
                }

                btnTanggal.addActionListener(e -> {
                    tanggalTerpilih[0] = tanggal;
                    kalender.dispose();
                });
                panelKalender.add(btnTanggal);
            }
            panelKalender.revalidate();
            panelKalender.repaint();
        };
        btnSebelumnya.addActionListener(e -> {
            bulanAktif[0] = bulanAktif[0].minusMonths(1);
            tampilkanBulan.run();
        });
        btnBerikutnya.addActionListener(e -> {
            bulanAktif[0] = bulanAktif[0].plusMonths(1);
            tampilkanBulan.run();
        });
        utama.add(header, BorderLayout.NORTH);
        utama.add(panelKalender, BorderLayout.CENTER);
        utama.add(panelBawah, BorderLayout.SOUTH);

        kalender.add(utama);

        tampilkanBulan.run();
        kalender.setVisible(true);

        return tanggalTerpilih[0];
    }

    private JPanel buatFieldTanggal(
        String label,
        boolean tanggalPinjam) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel lbl = buatDialogLabel(label);

        JTextField field = buatDialogField(tanggalPinjam
                        ? tanggalPinjamTerpilih.toString()
                        : tanggalKembaliTerpilih.toString()
        );

        field.setEditable(false);
        field.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        JButton btnKalender = new JButton("📅");
        btnKalender.setPreferredSize(new Dimension(48, 34));
        btnKalender.setFocusPainted(false);

        Runnable bukaKalender = () -> {
            LocalDate tanggalAwal = tanggalPinjam
                    ? tanggalPinjamTerpilih
                    : tanggalKembaliTerpilih;

            LocalDate tanggalMinimum = tanggalPinjam
                    ? LocalDate.now()
                    : tanggalPinjamTerpilih;

            LocalDate hasil = tampilkanKalender(
                    tanggalAwal,
                    tanggalMinimum
            );

            if (tanggalPinjam) {
                tanggalPinjamTerpilih = hasil;

                // Jika tanggal kembali lebih awal, sesuaikan otomatis
                if (tanggalKembaliTerpilih.isBefore(hasil)) {
                    tanggalKembaliTerpilih = hasil;
                }
            } else {
                tanggalKembaliTerpilih = hasil;
            }
            field.setText (tanggalPinjam
                            ? tanggalPinjamTerpilih.toString()
                            : tanggalKembaliTerpilih.toString()
            );
        };
        btnKalender.addActionListener(e -> bukaKalender.run());
        field.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                bukaKalender.run();
            }
        });
            panel.add(lbl, BorderLayout.NORTH);
            panel.add(field, BorderLayout.CENTER);
            panel.add(btnKalender, BorderLayout.EAST);
            return panel;
        }

    private void prosesAjukanPeminjaman() {
        if (keranjang.isEmpty()) {
            int[] rows = peralatanTable.getSelectedRows();

            if (rows.length == 0) {
                JOptionPane.showMessageDialog (this,"Pilih peralatan atau klik '+ Keranjang' terlebih dahulu.");
                return;
            }
            for (int row : rows) {
                int idPeralatan = (int) peralatanModel.getValueAt(row, 0);
                String nama = String.valueOf(peralatanModel.getValueAt(row, 1));
                int stok = (int) peralatanModel.getValueAt(row, 3);
                if (stok <= 0) {
                    JOptionPane.showMessageDialog (this, "Stok " + nama + " sedang habis.");
                    return;
                }
                keranjang.put(idPeralatan, 1);
                keranjangNama.put(idPeralatan, nama);
                keranjangStok.put(idPeralatan, stok);
            }
            updateTombolKeranjang();
        }
            tanggalPinjamTerpilih = LocalDate.now();
            tanggalKembaliTerpilih = LocalDate.now().plusDays(2);
            JDialog dialog = new JDialog (this, "Ajukan Peminjaman", true
        );

        dialog.setSize(460, 490);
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
        
        JPanel panelDaftarBarang = new JPanel();
        panelDaftarBarang.setLayout(new BoxLayout(panelDaftarBarang, BoxLayout.Y_AXIS));
        panelDaftarBarang.setBackground(Color.WHITE);

        Map<Integer, JSpinner> spinnerJumlahBarang = new LinkedHashMap<>();

        for (Map.Entry<Integer, Integer> entry : keranjang.entrySet()) {

            int id = entry.getKey();
            String nama = keranjangNama.getOrDefault(id, "ID " + id);
            int stok = keranjangStok.get(id);

            int jumlahAwal = Math.min(entry.getValue(), stok);

            JSpinner spinner = new JSpinner(new SpinnerNumberModel(jumlahAwal, 1, stok, 1));

            spinner.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 13));
            spinner.setPreferredSize(new Dimension(75, 32));

            spinnerJumlahBarang.put(id, spinner);

            JPanel infoBarang = new JPanel();
            infoBarang.setOpaque(false);
            infoBarang.setLayout(new BoxLayout(infoBarang, BoxLayout.Y_AXIS));

            JLabel lblNama = new JLabel(nama);
            lblNama.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 13));
            lblNama.setForeground(Theme.NAVY);

            JLabel lblStok = new JLabel("Stok tersedia: " + stok + " unit");
            lblStok.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
            lblStok.setForeground(Theme.MUTED);

            infoBarang.add(lblNama);
            infoBarang.add(Box.createVerticalStrut(3));
            infoBarang.add(lblStok);

            JPanel barisBarang = new JPanel(new BorderLayout(10, 0));
            barisBarang.setBackground(Color.WHITE);
            barisBarang.setBorder(new EmptyBorder(8, 5, 8, 5));
            barisBarang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

            barisBarang.add(infoBarang, BorderLayout.CENTER);
            barisBarang.add(spinner, BorderLayout.EAST);

            panelDaftarBarang.add(barisBarang);
            panelDaftarBarang.add(new JSeparator());
    }
    JScrollPane listScroll = new JScrollPane(panelDaftarBarang);
    listScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
    listScroll.setPreferredSize(new Dimension(400, 150));
    listScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

    JPanel fieldPinjam = buatFieldTanggal ("Tanggal Pinjam", true);
    JPanel fieldKembali = buatFieldTanggal ("Tanggal Rencana Kembali", false);
    JPanel btnRow = new JPanel (new FlowLayout(FlowLayout.RIGHT, 8, 0));

    btnRow.setOpaque(false);
    btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

    JButton btnKosongkan = Theme.createButton ("Kosongkan", Theme.DANGER, Color.WHITE);
    JButton btnBatal = Theme.createButton ("Batal", new Color(226, 232, 240), Theme.TEXT);
    JButton btnKirim = Theme.createButton ("Kirim Pengajuan", Theme.BLUE, Color.WHITE);

    btnKosongkan.addActionListener(e -> {
        keranjang.clear();
        keranjangNama.clear();
        updateTombolKeranjang();
        dialog.dispose();
    });

    btnBatal.addActionListener(e -> dialog.dispose());
    btnKirim.addActionListener(e -> {
        try {
            LocalDate pinjam = tanggalPinjamTerpilih;
            LocalDate kembali = tanggalKembaliTerpilih;

            if (pinjam.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog (dialog,"Tanggal pinjam tidak boleh sebelum hari ini.");
                return;
            }
            if (kembali.isBefore(pinjam)) {
                JOptionPane.showMessageDialog (dialog,"Tanggal kembali tidak boleh sebelum tanggal pinjam.");
                return;
            }
            peminjamanDAO.ajukanPeminjaman(
                currentUser.getIdPengguna(),
                pinjam.toString(),
                kembali.toString(),
                new LinkedHashMap<>(keranjang)
            );
            keranjang.clear();
            keranjangNama.clear();
            updateTombolKeranjang();
            loadPeminjaman();
            dialog.dispose();
            JOptionPane.showMessageDialog (this,"Pengajuan peminjaman berhasil dikirim (Status: MENUNGGU).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                dialog,
                "Gagal mengajukan peminjaman: " + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    });
        btnRow.add(btnKosongkan);
        btnRow.add(btnBatal);
        btnRow.add(btnKirim);

        body.add(header);
        body.add(Box.createVerticalStrut(10));
        body.add(listScroll);
        body.add(Box.createVerticalStrut(14));
        body.add(fieldPinjam);
        body.add(Box.createVerticalStrut(12));
        body.add(fieldKembali);
        body.add(Box.createVerticalStrut(20));
        body.add(btnRow);

        dialog.add(body);
        dialog.getRootPane().setDefaultButton(btnKirim);
        dialog.setVisible(true);
    }

    private void prosesAjukanPengembalian() {
        try {
            // Ambil peminjaman milik pengguna yang sudah disetujui
            List<Peminjaman> daftarPeminjaman = peminjamanDAO.findByUser(currentUser.getIdPengguna());
            JComboBox<Peminjaman> cmbPeminjaman = new JComboBox<>();

            for (Peminjaman pm : daftarPeminjaman) {
                if ("DISETUJUI".equalsIgnoreCase(pm.getStatus())) {
                    cmbPeminjaman.addItem(pm);
                }
            }
            // Tampilkan ID peminjaman pada pilihan
            cmbPeminjaman.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent (list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Peminjaman) {
                        Peminjaman pm = (Peminjaman) value;
                        setText("Peminjaman #" + pm.getIdPeminjaman());
                    }
                    return this;
                }
            });
            if (cmbPeminjaman.getItemCount() == 0) {
                JOptionPane.showMessageDialog (this, "Tidak ada peminjaman yang bisa dikembalikan.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // Field tanggal dan catatan
            JTextField txtTanggal = new JTextField(java.time.LocalDate.now().toString());

            JTextArea txtCatatan = new JTextArea(4, 20);
            txtCatatan.setLineWrap(true);
            txtCatatan.setWrapStyleWord(true);

            // Panel daftar barang
            JPanel panelDetail = new JPanel();
            panelDetail.setLayout(new BoxLayout(panelDetail, BoxLayout.Y_AXIS));
            panelDetail.setBackground(Color.WHITE);

            Map<Integer, JComboBox<String>> pilihanKondisi = new LinkedHashMap<>();
            // Mengisi daftar barang sesuai peminjaman terpilih
            Runnable muatDetail = () -> {
                panelDetail.removeAll();
                pilihanKondisi.clear();
                Peminjaman pm = (Peminjaman) cmbPeminjaman.getSelectedItem();
                if (pm != null) {
                    try {
                        Map<Integer, Integer> detail = pengembalianDAO.ambilDetailPeminjaman (pm.getIdPeminjaman());

                        for (Map.Entry<Integer, Integer> entry
                                : detail.entrySet()) {

                            int idPeralatan = entry.getKey();
                            int jumlah = entry.getValue();
                            Peralatan barang = peralatanDAO.findById(idPeralatan);
                            String namaBarang = barang != null
                                    ? barang.getNama()
                                    : "Barang #" + idPeralatan;
                            JPanel baris = new JPanel(new BorderLayout(10, 5));
                            baris.setBackground(Color.WHITE);
                            JLabel label = new JLabel (namaBarang + " (Jumlah: " + jumlah + ")");
                            JComboBox<String> cmbKondisi =
                                    new JComboBox<>(new String[]{"BAIK", "RUSAK"}
                            );
                            pilihanKondisi.put (idPeralatan, cmbKondisi);
                            baris.add(label, BorderLayout.CENTER);
                            baris.add(cmbKondisi, BorderLayout.EAST);
                            baris.setBorder(new EmptyBorder(8, 5, 8, 5));
                            panelDetail.add(baris);
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Gagal mengambil detail barang: "
                                        + ex.getMessage()
                        );
                    }
                }
                panelDetail.revalidate();
                panelDetail.repaint();
            };
            cmbPeminjaman.addActionListener(e -> muatDetail.run());
            muatDetail.run();

            // Panel form
            JPanel form = new JPanel(new BorderLayout(10, 10));
            form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(15, 15, 15, 15));

            JPanel bagianAtas = new JPanel(new GridLayout(2, 2, 10, 10));
            bagianAtas.setBackground(Color.WHITE);
            bagianAtas.add(new JLabel("Pilih Peminjaman"));
            bagianAtas.add(cmbPeminjaman);
            bagianAtas.add(new JLabel("Tanggal Kembali (yyyy-mm-dd)"));
            bagianAtas.add(txtTanggal);

            JPanel bagianTengah = new JPanel(new BorderLayout(5, 5));
            bagianTengah.setBackground(Color.WHITE);
            bagianTengah.add (new JLabel("Daftar Barang dan Kondisi"), BorderLayout.NORTH);
            bagianTengah.add(new JScrollPane(panelDetail), BorderLayout.CENTER);

            JPanel bagianBawah = new JPanel(new BorderLayout(5, 5));
            bagianBawah.setBackground(Color.WHITE);
            bagianBawah.add(new JLabel("Catatan Pengembalian"), BorderLayout.NORTH);
            bagianBawah.add(new JScrollPane(txtCatatan), BorderLayout.CENTER);

            JPanel isi = new JPanel(new BorderLayout(10, 10));
            isi.setBackground(Color.WHITE);
            isi.add(bagianAtas, BorderLayout.NORTH);
            isi.add(bagianTengah, BorderLayout.CENTER);
            isi.add(bagianBawah, BorderLayout.SOUTH);

            form.add(isi, BorderLayout.CENTER);

            JButton btnKirim = Theme.createButton("Kirim Pengajuan", Theme.BLUE, Color.WHITE);
            JButton btnBatal = Theme.createButton("Batal", Theme.MUTED, Color.WHITE);

            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            tombol.setBackground(Color.WHITE);
            tombol.add(btnBatal);
            tombol.add(btnKirim);
            form.add(tombol, BorderLayout.SOUTH);

            JDialog dialog = new JDialog(this, "Form Pengembalian", true);
            dialog.setContentPane(form);
            dialog.setSize(550, 550);
            dialog.setLocationRelativeTo(this);

            btnBatal.addActionListener(e -> dialog.dispose());
            btnKirim.addActionListener(e -> {
                try {
                    Peminjaman pm = (Peminjaman) cmbPeminjaman.getSelectedItem();
                    if (pm == null) {
                        return;
                    }
                    String tanggal = txtTanggal.getText().trim();

                    // Validasi format tanggal
                    java.sql.Date.valueOf(tanggal);

                    Map<Integer, Integer> detail =
                            pengembalianDAO.ambilDetailPeminjaman(
                                    pm.getIdPeminjaman()
                            );
                    Map<Integer, String> kondisi =
                            new LinkedHashMap<>();
                    for (Map.Entry<Integer, JComboBox<String>> entry
                            : pilihanKondisi.entrySet()) {
                        kondisi.put(
                                entry.getKey(),
                                (String) entry.getValue().getSelectedItem()
                        );
                    }
                    if (detail.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                dialog,
                                "Detail barang peminjaman tidak ditemukan."
                        );
                        return;
                    }

                    int idPengembalian =
                        pengembalianDAO.ajukanPengembalian(
                                pm.getIdPeminjaman(),
                                tanggal,
                                txtCatatan.getText().trim(),
                                detail,
                                kondisi
                        );

                if (idPengembalian > 0) {
                        JOptionPane.showMessageDialog(
                                dialog,
                                "Pengajuan pengembalian berhasil dikirim."
                        );

                        dialog.dispose();
                        loadPengembalian();

                    } else {
                        JOptionPane.showMessageDialog(
                                dialog,
                                "Pengajuan pengembalian gagal."
                        );
                    }

                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "Format tanggal tidak valid. Gunakan yyyy-mm-dd."
                    );

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "Gagal mengajukan pengembalian: "
                                    + ex.getMessage()
                    );
                }
            });

            dialog.setVisible(true);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat peminjaman: " + ex.getMessage()
            );
        }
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