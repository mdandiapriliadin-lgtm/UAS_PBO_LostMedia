package ui;

import dao.MediaArsipDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.MediaArsip;

public class MainFrame extends JFrame {

    private final MediaArsipDAO dao = new MediaArsipDAO();

    private JTextField txtId;
    private JTextField txtJudul;
    private JComboBox<String> cmbKategori;
    private JTextField txtTahun;
    private JTextField txtSumber;
    private JTextField txtLokasi;
    private JTextField txtUrl;
    private JComboBox<String> cmbStatus;
    private JTextArea txtCatatan;

    private JTextField txtCari;
    private JComboBox<String> cmbFilterStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Lost Media & Digital Archive Registry");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);

        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel atas: pencarian & filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topPanel.setBorder(BorderFactory.createTitledBorder("Pencarian & Filter"));

        txtCari = new JTextField(22);
        cmbFilterStatus = new JComboBox<>(new String[]{
            "Semua", "Hilang Total", "Sebagian", "Ditemukan", "Terarsip"
        });
        JButton btnCari = new JButton("Cari");
        JButton btnResetFilter = new JButton("Tampilkan Semua");

        topPanel.add(new JLabel("Kata Kunci:"));
        topPanel.add(txtCari);
        topPanel.add(new JLabel("Status:"));
        topPanel.add(cmbFilterStatus);
        topPanel.add(btnCari);
        topPanel.add(btnResetFilter);

        add(topPanel, BorderLayout.NORTH);

        // Panel tengah: tabel arsip
        String[] columns = {
            "ID", "Judul", "Kategori", "Tahun", "Sumber Jejak",
            "Lokasi Fisik", "URL Referensi", "Status", "Catatan"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Daftar Arsip Media"));
        add(tableScroll, BorderLayout.CENTER);

        // Panel bawah: form CRUD + tombol aksi
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Form Data Arsip"));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(8);
        txtId.setEditable(false);
        txtJudul = new JTextField(24);
        cmbKategori = new JComboBox<>(new String[]{
            "Film / TV", "Musik / Audio", "Game", "Website / Digital", "Publikasi Cetak", "Lainnya"
        });
        txtTahun = new JTextField(8);
        txtSumber = new JTextField(22);
        txtLokasi = new JTextField(20);
        txtUrl = new JTextField(24);
        cmbStatus = new JComboBox<>(new String[]{
            "Hilang Total", "Sebagian", "Ditemukan", "Terarsip"
        });
        txtCatatan = new JTextArea(2, 30);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        JScrollPane catatanScroll = new JScrollPane(txtCatatan);
        catatanScroll.setPreferredSize(new Dimension(260, 48));

        // Baris 0
        addField(formPanel, gbc, 0, 0, "ID:", txtId);
        addField(formPanel, gbc, 2, 0, "Judul*:", txtJudul);
        addField(formPanel, gbc, 4, 0, "Kategori:", cmbKategori);

        // Baris 1
        addField(formPanel, gbc, 0, 1, "Tahun Rilis*:", txtTahun);
        addField(formPanel, gbc, 2, 1, "Sumber Jejak:", txtSumber);
        addField(formPanel, gbc, 4, 1, "Status:", cmbStatus);

        // Baris 2
        addField(formPanel, gbc, 0, 2, "Lokasi Fisik:", txtLokasi);
        addField(formPanel, gbc, 2, 2, "URL Referensi:", txtUrl);
        addField(formPanel, gbc, 4, 2, "Catatan:", catatanScroll);

        bottomPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnBersihkan);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Event tombol
        btnCari.addActionListener(e -> loadData());
        btnResetFilter.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterStatus.setSelectedIndex(0);
            loadData();
        });
        btnTambah.addActionListener(e -> tambahData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersihkan.addActionListener(e -> bersihkanForm());
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, java.awt.Component comp) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void loadData() {
        String keyword = txtCari.getText();
        String status = (String) cmbFilterStatus.getSelectedItem();

        try {
            List<MediaArsip> items = dao.findAll(keyword, status);
            tableModel.setRowCount(0);
            for (MediaArsip m : items) {
                tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getJudul(),
                    m.getKategori(),
                    m.getTahunRilis(),
                    m.getSumberJejak(),
                    m.getLokasiFisik(),
                    m.getUrlReferensi(),
                    m.getStatusArsip(),
                    m.getCatatan()
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data dari database: " + ex.getMessage());
        }
    }

    private MediaArsip ambilForm(boolean includeId) {
        String judul = txtJudul.getText().trim();
        if (judul.isEmpty()) {
            showInfo("Judul wajib diisi.");
            return null;
        }

        int tahun;
        try {
            tahun = Integer.parseInt(txtTahun.getText().trim());
        } catch (NumberFormatException ex) {
            showInfo("Tahun rilis harus berupa angka (contoh: 1998).");
            return null;
        }

        MediaArsip media = new MediaArsip();
        if (includeId) {
            if (txtId.getText().trim().isEmpty()) {
                showInfo("Pilih baris data pada tabel terlebih dahulu.");
                return null;
            }
            media.setId(Integer.parseInt(txtId.getText().trim()));
        }

        media.setJudul(judul);
        media.setKategori((String) cmbKategori.getSelectedItem());
        media.setTahunRilis(tahun);
        media.setSumberJejak(txtSumber.getText().trim());
        media.setLokasiFisik(txtLokasi.getText().trim());
        media.setUrlReferensi(txtUrl.getText().trim());
        media.setStatusArsip((String) cmbStatus.getSelectedItem());
        media.setCatatan(txtCatatan.getText().trim());
        return media;
    }

    private void tambahData() {
        MediaArsip media = ambilForm(false);
        if (media == null) {
            return;
        }
        try {
            if (dao.insert(media)) {
                showInfo("Data arsip berhasil ditambahkan.");
                bersihkanForm();
                loadData();
            }
        } catch (SQLException ex) {
            showError("Gagal menambah data: " + ex.getMessage());
        }
    }

    private void updateData() {
        MediaArsip media = ambilForm(true);
        if (media == null) {
            return;
        }
        try {
            if (dao.update(media)) {
                showInfo("Data arsip berhasil diperbarui.");
                bersihkanForm();
                loadData();
            }
        } catch (SQLException ex) {
            showError("Gagal memperbarui data: " + ex.getMessage());
        }
    }

    private void hapusData() {
        if (txtId.getText().trim().isEmpty()) {
            showInfo("Pilih baris data yang ingin dihapus.");
            return;
        }
        int id = Integer.parseInt(txtId.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus arsip dengan ID " + id + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (dao.delete(id)) {
                showInfo("Data arsip berhasil dihapus.");
                bersihkanForm();
                loadData();
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus data: " + ex.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        txtJudul.setText(nullSafe(tableModel.getValueAt(row, 1)));
        cmbKategori.setSelectedItem(nullSafe(tableModel.getValueAt(row, 2)));
        txtTahun.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        txtSumber.setText(nullSafe(tableModel.getValueAt(row, 4)));
        txtLokasi.setText(nullSafe(tableModel.getValueAt(row, 5)));
        txtUrl.setText(nullSafe(tableModel.getValueAt(row, 6)));
        cmbStatus.setSelectedItem(nullSafe(tableModel.getValueAt(row, 7)));
        txtCatatan.setText(nullSafe(tableModel.getValueAt(row, 8)));
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtJudul.setText("");
        cmbKategori.setSelectedIndex(0);
        txtTahun.setText("");
        txtSumber.setText("");
        txtLokasi.setText("");
        txtUrl.setText("");
        cmbStatus.setSelectedIndex(0);
        txtCatatan.setText("");
        table.clearSelection();
    }

    private String nullSafe(Object val) {
        return val == null ? "" : val.toString();
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}