
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HalamanPengembalian extends JPanel {
    private final Pengguna user;
    private final PengembalianDAO dao = new PengembalianDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID Pengembalian", "ID Peminjaman", "Peminjam", "Tanggal Kembali", "Status", "Catatan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public HalamanPengembalian(JFrame owner, Pengguna user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel(user instanceof Admin ? "Kelola Pengembalian" : "Pengajuan Pengembalian Saya");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        title.setForeground(Theme.NAVY);
        
        JLabel sub = new JLabel(user instanceof Admin ? "Periksa kondisi barang, lalu setujui atau tolak pengembalian." : "Ajukan pengembalian untuk peminjaman yang sudah disetujui.");
        sub.setForeground(Theme.MUTED);

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);

        root.add(head, BorderLayout.NORTH);
        Theme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        root.add(scroll, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton refresh = Theme.createButton("Refresh", new Color(226, 232, 240), Theme.TEXT);

        refresh.addActionListener(e -> load());
        actions.add(refresh);

        if (user instanceof Admin) {
            JButton detail = Theme.createButton("Lihat Detail", Theme.BLUE, Color.WHITE);
            JButton approve = Theme.createButton("Setujui", Theme.SUCCESS, Color.WHITE);
            JButton reject = Theme.createButton("Tolak", Theme.DANGER, Color.WHITE);

            detail.addActionListener(e -> showDetail());
            approve.addActionListener(e -> process(true));
            reject.addActionListener(e -> process(false));

            actions.add(detail);
            actions.add(approve);
            actions.add(reject);
        } else {
            JButton submit = Theme.createButton("+ Ajukan Pengembalian", Theme.BLUE, Color.WHITE);
            submit.addActionListener(e -> formPengembalian());
            actions.add(submit);
        }

        root.add(actions, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
        load();
    }

    public void load() {
        String sql =
            "SELECT pg.id_pengembalian, pg.id_peminjaman, u.nama, " +
            "pg.tanggal_kembali, pg.status_pengembalian, pg.catatan " +
            "FROM pengembalian pg " +
            "JOIN peminjaman pm ON pm.id_peminjaman = pg.id_peminjaman " +
            "JOIN users u ON u.id_user = pm.id_user " +
            (user instanceof Admin ? "" : "WHERE pm.id_user = ? ") +
            "ORDER BY pg.id_pengembalian DESC";
        new Thread(() -> {
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p = c.prepareStatement(sql)
            ) {
                if (!(user instanceof Admin)) {
                    p.setInt(1, user.getIdPengguna());
                }

                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        rows.add(new Object[]{r.getInt(1), r.getInt(2), r.getString(3), r.getString(4), r.getString(5), r.getString(6)});
                    }
                }
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Object[] row : rows) {
                        model.addRow(row);
                    }
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> error("Gagal memuat pengembalian", ex));
            }
        }, "Thread-MuatPengembalian").start();
    }

    private void formPengembalian() {
        JComboBox<String> loanBox = new JComboBox<>();
        Map<String, Integer> loanIds = new LinkedHashMap<>();
        String sql =
            "SELECT pm.id_peminjaman, pm.tanggal_pinjam, " +
            "pm.tanggal_rencana_kembali " +
            "FROM peminjaman pm " +
            "WHERE pm.id_user = ? " +
            "AND pm.status = 'DISETUJUI' " +
            "AND NOT EXISTS (" +
            "SELECT 1 FROM pengembalian pg " +
            "WHERE pg.id_peminjaman = pm.id_peminjaman) " +
            "ORDER BY pm.id_peminjaman DESC";
        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(sql)
        ) {
            p.setInt(1, user.getIdPengguna());

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String label = "Peminjaman #" + r.getInt(1) + " | " + r.getString(2) + " s/d " + r.getString(3);
                    loanBox.addItem(label);
                    loanIds.put(label, r.getInt(1));
                }
            }
        } catch (SQLException ex) {
            error("Gagal memuat peminjaman", ex);
            return;
        }

        if (loanBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Belum ada peminjaman yang dapat dikembalikan."
            );
            return;
        }

        JTextArea catatan = new JTextArea(3, 24);
        catatan.setLineWrap(true);
        catatan.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Pilih peminjaman"));
        form.add(loanBox);
        form.add(new JLabel("Catatan pengembalian"));
        form.add(new JScrollPane(catatan));

        if (JOptionPane.showConfirmDialog(
            this,
            form,
            "Ajukan Pengembalian",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        ) != JOptionPane.OK_OPTION) {
            return;
        }

        int idLoan = loanIds.get(loanBox.getSelectedItem());
        Map<Integer, Integer> qty = new LinkedHashMap<>();
        Map<Integer, String> conditions = new LinkedHashMap<>();
        String detailSql =
            "SELECT dp.id_peralatan, dp.jumlah, p.nama " +
            "FROM detail_peminjaman dp " +
            "JOIN peralatan p ON p.id_peralatan = dp.id_peralatan " +
            "WHERE dp.id_peminjaman = ?";
        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(detailSql)
        ) {
            p.setInt(1, idLoan);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    int id = r.getInt(1);
                    qty.put(id, r.getInt(2));

                    String[] opts = {"BAIK", "RUSAK", "PERLU PERBAIKAN"};

                    String chosen = (String) JOptionPane.showInputDialog(
                        this,
                        "Kondisi " + r.getString(3) +
                        " (jumlah: " + r.getInt(2) + ")",
                        "Kondisi Barang",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        opts,
                        opts[0]
                    );
                    if (chosen == null) {
                        return;
                    }
                    conditions.put(id, chosen);
                }
            }
        } catch (SQLException ex) {
            error("Gagal membaca detail peminjaman", ex);
            return;
        }

        try {
            int newId = dao.ajukanPengembalian(
                idLoan,
                LocalDate.now().toString(),
                catatan.getText().trim(),
                qty,
                conditions
            );
            if (newId > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Pengajuan pengembalian #" + newId +
                    " berhasil dikirim."
                );
                load();
            }
        } catch (Exception ex) {
            error("Gagal mengajukan pengembalian", ex);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pengembalian terlebih dahulu."
            );
            return -1;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void process(boolean approve) {
        int id = selectedId();

        if (id < 0) { return; }

        String status = String.valueOf(model.getValueAt(table.getSelectedRow(), 4));

        if (!"MENUNGGU".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                this,
                "Hanya pengajuan berstatus MENUNGGU yang dapat diproses."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            approve
                ? "Setujui pengembalian ini? Stok barang berkondisi BAIK akan ditambahkan."
                : "Tolak pengembalian ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean ok = approve ? dao.setujuiPengembalian(id) : dao.tolakPengembalian(id);
            JOptionPane.showMessageDialog(
                this,
                ok
                    ? (approve ? "Pengembalian disetujui dan stok diperbarui." : "Pengembalian ditolak.") : "Data tidak dapat diproses."
            );
            load();

        } catch (Exception ex) {
            error("Gagal memproses pengembalian", ex);
        }
    }

    private void showDetail() {
        int id = selectedId();
        if (id < 0) { return; }

        String sql =
            "SELECT p.nama, dp.jumlah, dp.kondisi_kembali " +
            "FROM detail_pengembalian dp " +
            "JOIN peralatan p ON p.id_peralatan = dp.id_peralatan " +
            "WHERE dp.id_pengembalian = ?";
        StringBuilder b = new StringBuilder();

        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(sql)
        ) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    b.append("• ").append(r.getString(1)).append(" | Jumlah: ").append(r.getInt(2)).append(" | Kondisi: ").append(r.getString(3)).append("\n");
                }
            }

        } catch (SQLException ex) {
            error("Gagal membaca detail", ex);
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            b.length() == 0
                ? "Detail tidak ditemukan."
                : b.toString(),
            "Detail Pengembalian #" + id,
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void error(String m, Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            m + ": " + ex.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }
}