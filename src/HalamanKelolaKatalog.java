
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HalamanKelolaKatalog extends JPanel {
    private final PeralatanDAO peralatanDAO = new PeralatanDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();
    private final DefaultTableModel alatModel = model(
        new String[]{
            "ID", "Kategori", "Nama", "Jenis",
            "Stok", "Kondisi", "Deskripsi"
        }
    );
    private final DefaultTableModel kategoriModel = model(
        new String[]{
            "ID", "Nama Kategori", "Deskripsi"
        }
    );

    private final JTable alatTable = new JTable(alatModel);
    private final JTable kategoriTable = new JTable(kategoriModel);

    public HalamanKelolaKatalog(JFrame owner) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Kelola Katalog CamSpace");
        title.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        title.setForeground(Theme.NAVY);

        JLabel sub = new JLabel("Tambah, ubah, dan hapus data peralatan serta kategori.");
        sub.setForeground(Theme.MUTED);

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);

        root.add(head, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Data Peralatan", buildAlatPanel());
        tabs.addTab("Kategori", buildKategoriPanel());

        root.add(tabs, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);
        loadAlat();
        loadKategori();
    }

    private static DefaultTableModel model(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel buildAlatPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Theme.BACKGROUND);
        p.setBorder(new EmptyBorder(14, 4, 4, 4));

        Theme.styleTable(alatTable);

        JScrollPane sc = new JScrollPane(alatTable);
        sc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        p.add(sc, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton add = Theme.createButton("+ Tambah Peralatan", Theme.BLUE, Color.WHITE);
        JButton edit = Theme.createButton("Edit", Theme.WARNING, Color.WHITE);
        JButton del = Theme.createButton("Hapus", Theme.DANGER, Color.WHITE);
        JButton refresh = Theme.createButton("Refresh", new Color(226, 232, 240), Theme.TEXT);

        add.addActionListener(e -> formAlat(null));

        edit.addActionListener(e -> {
            int r = alatTable.getSelectedRow();
            if (r < 0) {
                warn("Pilih peralatan terlebih dahulu.");
                return;
            }
            formAlat((Integer) alatModel.getValueAt(r, 0));
        });

        del.addActionListener(e -> hapusAlat());
        refresh.addActionListener(e -> loadAlat());

        actions.add(add);
        actions.add(edit);
        actions.add(del);
        actions.add(refresh);
        p.add(actions, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildKategoriPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Theme.BACKGROUND);
        p.setBorder(new EmptyBorder(14, 4, 4, 4));

        Theme.styleTable(kategoriTable);

        JScrollPane sc = new JScrollPane(kategoriTable);
        sc.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        p.add(sc, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton add = Theme.createButton("+ Tambah Kategori", Theme.BLUE, Color.WHITE);
        JButton edit = Theme.createButton("Edit", Theme.WARNING, Color.WHITE);
        JButton del = Theme.createButton("Hapus", Theme.DANGER, Color.WHITE);
        JButton refresh = Theme.createButton("Refresh", new Color(226, 232, 240), Theme.TEXT);

        add.addActionListener(e -> formKategori(null));

        edit.addActionListener(e -> {
            int r = kategoriTable.getSelectedRow();
            if (r < 0) {
                warn("Pilih kategori terlebih dahulu.");
                return;
            }
            formKategori((Integer) kategoriModel.getValueAt(r, 0));
        });

        del.addActionListener(e -> hapusKategori());
        refresh.addActionListener(e -> loadKategori());

        actions.add(add);
        actions.add(edit);
        actions.add(del);
        actions.add(refresh);
        p.add(actions, BorderLayout.SOUTH);

        return p;
    }

    public void loadAlat() {
        new Thread(() -> {
            try {
                java.util.Map<Integer, String> kategoriMap = new java.util.HashMap<>();
                for (KategoriDAO.Kategori k : kategoriDAO.findAll()) {
                    kategoriMap.put(k.getId(), k.getNama());
                }
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                for (Peralatan a : peralatanDAO.findAll()) {
                    String kategori = kategoriMap.getOrDefault(a.getIdKategori(), "-");
                    rows.add(new Object[]{a.getId(), kategori, a.getNama(), a.getJenis(), a.getStok(), a.getKondisi(), a.getDeskripsi()});
                }
                SwingUtilities.invokeLater(() -> {
                    alatModel.setRowCount(0);
                    for (Object[] row : rows) {
                        alatModel.addRow(row);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> error("Gagal memuat peralatan", ex));
            }
        }, "Thread-MuatAlat").start();
    }

    public void loadKategori() {
        new Thread(() -> {
            try {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                for (KategoriDAO.Kategori k : kategoriDAO.findAll()) {
                    rows.add(new Object[]{k.getId(), k.getNama(), k.getDeskripsi()});
                }
                SwingUtilities.invokeLater(() -> {
                    kategoriModel.setRowCount(0);
                    for (Object[] row : rows) {
                        kategoriModel.addRow(row);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> error("Gagal memuat kategori", ex));
            }
        }, "Thread-MuatKategori").start();
    }

    private void formAlat(Integer id) {
        Peralatan old = null;
        if (id != null) {
            try {
                old = peralatanDAO.findById(id);
            } catch (SQLException ex) {
                error("Gagal membaca peralatan", ex);
                return;
            }
        }

        final Peralatan existing = old;
        List<KategoriDAO.Kategori> cats;

        try {
            cats = kategoriDAO.findAll();
        } catch (SQLException ex) {
            error("Gagal memuat kategori", ex);
            return;
        }

        if (cats.isEmpty()) {
            warn("Buat kategori terlebih dahulu sebelum menambah peralatan.");
            return;
        }

        JComboBox<KategoriDAO.Kategori> kategori = new JComboBox<>(cats.toArray(new KategoriDAO.Kategori[0]));
        JTextField nama = new JTextField(existing == null ? "" : existing.getNama(), 20);
        JTextField stok = new JTextField(existing == null ? "0" : String.valueOf(existing.getStok()), 20);
        JTextField deskripsi = new JTextField(existing == null ? "" : existing.getDeskripsi(), 20);
        JComboBox<String> jenis = new JComboBox<>(new String[]{"KAMERA", "LENSA", "TRIPOD", "AKSESORIS"});

        if (existing != null) {
            jenis.setSelectedItem(existing.getJenis().toUpperCase());
            for (int i = 0; i < cats.size(); i++) {
                if (cats.get(i).getId() == existing.getIdKategori()) {
                    kategori.setSelectedIndex(i);
                }
            }
        }

        JComboBox<String> kondisi = new JComboBox<>(new String[]{"BAIK", "PERLU PERBAIKAN", "RUSAK"});

        if (existing != null) {
            kondisi.setSelectedItem(existing.getKondisi());
        }

        JTextField foto = new JTextField("", 18);
        foto.setEditable(false);
        final File[] selected = {null};

        JButton pilih = Theme.createButton("Pilih Foto", new Color(226, 232, 240), Theme.TEXT);
        pilih.addActionListener(e -> {JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selected[0] = fc.getSelectedFile();
                foto.setText(selected[0].getAbsolutePath());
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));

        form.add(new JLabel("Kategori"));
        form.add(kategori);
        form.add(new JLabel("Nama peralatan"));
        form.add(nama);
        form.add(new JLabel("Jenis"));
        form.add(jenis);
        form.add(new JLabel("Stok"));
        form.add(stok);
        form.add(new JLabel("Kondisi"));
        form.add(kondisi);
        form.add(new JLabel("Deskripsi"));
        form.add(deskripsi);
        form.add(new JLabel("Foto (opsional)"));

        JPanel photoRow = new JPanel(new BorderLayout(5, 0));
        photoRow.add(foto);
        photoRow.add(pilih, BorderLayout.EAST);

        form.add(photoRow);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            id == null ? "Tambah Peralatan" : "Edit Peralatan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String n = nama.getText().trim();
            int s = Integer.parseInt(stok.getText().trim());

            if (n.isEmpty() || s < 0) {
                throw new IllegalArgumentException(
                    "Nama wajib diisi dan stok tidak boleh negatif."
                );
            }

            KategoriDAO.Kategori cat = (KategoriDAO.Kategori) kategori.getSelectedItem();
            String j = (String) jenis.getSelectedItem();
            String k = (String) kondisi.getSelectedItem();
            Peralatan data;

            if ("KAMERA".equals(j)) {
                data = new Kamera(
                    id == null ? 0 : id,
                    cat.getId(), n, deskripsi.getText().trim(), s, k
                );
            } else if ("LENSA".equals(j)) {
                data = new Lensa(
                    id == null ? 0 : id,
                    cat.getId(), n, deskripsi.getText().trim(), s, k
                );
            } else if ("TRIPOD".equals(j)) {
                data = new Tripod(
                    id == null ? 0 : id,
                    cat.getId(), n, deskripsi.getText().trim(), s, k
                );
            } else {
                data = new Aksesori(
                    id == null ? 0 : id,
                    cat.getId(), n, deskripsi.getText().trim(), s, k
                );
            }

            int savedId;

            if (id == null) {
                savedId = peralatanDAO.insert(data);
                if (savedId < 1) {
                    throw new SQLException("ID peralatan tidak berhasil dibuat.");
                }
            } else {
                if (!peralatanDAO.update(data)) {
                    throw new SQLException("Data tidak berubah.");
                }
                savedId = id;
            }

            if (selected[0] != null) {
                File dir = new File("assets");
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                String ext = extension(selected[0].getName());
                Files.copy(selected[0].toPath(), new File(dir, "peralatan_" + savedId + ext).toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            loadAlat();
            JOptionPane.showMessageDialog(this, "Data peralatan berhasil disimpan.");

        } catch (NumberFormatException ex) {
            warn("Stok harus berupa angka bulat.");
        } catch (Exception ex) {
            error("Gagal menyimpan peralatan", ex);
        }
    }

    private String extension(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? ".png" : name.substring(i).toLowerCase();
    }

    private void hapusAlat() {
        int r = alatTable.getSelectedRow();
        if (r < 0) {
            warn("Pilih peralatan terlebih dahulu.");
            return;
        }

        int id = (Integer) alatModel.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(
            this,
            "Hapus peralatan terpilih?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (peralatanDAO.delete(id)) {
                loadAlat();
                JOptionPane.showMessageDialog(this, "Peralatan dihapus.");
            }
        } catch (SQLException ex) {
            error(
                "Tidak dapat menghapus peralatan yang sudah memiliki transaksi. Hapus dibatalkan.",
                ex
            );
        }
    }

    private void formKategori(Integer id) {
        String oldName = "";
        String oldDesc = "";

        if (id != null) {
            for (int i = 0; i < kategoriModel.getRowCount(); i++) {
                if ((Integer) kategoriModel.getValueAt(i, 0) == id) {
                    oldName = String.valueOf(kategoriModel.getValueAt(i, 1));
                    oldDesc = String.valueOf(kategoriModel.getValueAt(i, 2));
                }
            }
        }

        JTextField nama = new JTextField(oldName, 22);
        JTextField desc = new JTextField(oldDesc, 22);

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Nama kategori"));
        p.add(nama);
        p.add(new JLabel("Deskripsi"));
        p.add(desc);

        if (JOptionPane.showConfirmDialog(
            this,
            p,
            id == null ? "Tambah Kategori" : "Edit Kategori",
            JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (nama.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Nama kategori wajib diisi.");
            }
            if (id == null) {
                kategoriDAO.insert(nama.getText().trim(), desc.getText().trim());
            } else {
                kategoriDAO.update(id, nama.getText().trim(), desc.getText().trim());
            }
            loadKategori();
            loadAlat();
        } catch (Exception ex) {
            error("Gagal menyimpan kategori", ex);
        }
    }

    private void hapusKategori() {
        int r = kategoriTable.getSelectedRow();
        if (r < 0) {
            warn("Pilih kategori terlebih dahulu.");
            return;
        }

        int id = (Integer) kategoriModel.getValueAt(r, 0);

        if (JOptionPane.showConfirmDialog(
            this,
            "Hapus kategori terpilih?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            kategoriDAO.delete(id);
            loadKategori();
            loadAlat();
        } catch (SQLException ex) {
            error(
                "Kategori masih digunakan oleh peralatan sehingga tidak dapat dihapus.",
                ex
            );
        }
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(
            this, m, "Informasi", JOptionPane.WARNING_MESSAGE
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