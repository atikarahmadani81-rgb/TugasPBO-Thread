import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormCRUD extends JFrame {
    private final ProdukDAO dao = new ProdukDAO();
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnMuat = new JButton("Muat Data");
    private final JLabel lblStatus = new JLabel("Siap");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Kode", "Nama", "Harga"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private interface Tugas {
        void jalankan() throws Exception;
    }

    public FormCRUD() {
        super("CRUD Produk - Gadget Store");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);

        JPanel input = new JPanel(new GridLayout(3, 2, 5, 5));
        input.add(new JLabel("Kode"));
        input.add(txtKode);
        input.add(new JLabel("Nama"));
        input.add(txtNama);
        input.add(new JLabel("Harga"));
        input.add(txtHarga);

        JPanel tombol = new JPanel();
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnMuat);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(input, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> {
            String kode = txtKode.getText().trim(), nama = txtNama.getText().trim(), harga = txtHarga.getText().trim();
            if (lengkap(kode, nama, harga)) {
                proses("Saving...", () -> dao.tambah(kode, nama, harga));
            }
        });
        btnUbah.addActionListener(e -> {
            String kode = txtKode.getText().trim(), nama = txtNama.getText().trim(), harga = txtHarga.getText().trim();
            if (lengkap(kode, nama, harga)) {
                proses("Updating...", () -> dao.ubah(kode, nama, harga));
            }
        });
        btnHapus.addActionListener(e -> {
            String kode = txtKode.getText().trim();
            if (!kode.isEmpty() && JOptionPane.showConfirmDialog(this, "Hapus kode " + kode + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                proses("Deleting...", () -> dao.hapus(kode));
            }
        });
        btnMuat.addActionListener(e -> proses("Loading...", () -> { }));

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                txtKode.setText((String) model.getValueAt(baris, 0));
                txtNama.setText((String) model.getValueAt(baris, 1));
                txtHarga.setText((String) model.getValueAt(baris, 2));
            }
        });

        proses("Loading...", () -> { });
    }

    private boolean lengkap(String kode, String nama, String harga) {
        if (kode.isEmpty() || nama.isEmpty() || !harga.matches("\\d{1,9}")) {
            JOptionPane.showMessageDialog(this, "Isi semua kolom. Harga harus angka (maksimal 9 digit).");
            return false;
        }
        return true;
    }

    // THREAD: database di thread lain -> invokeLater -> update GUI
    private void proses(String pesan, Tugas tugas) {
        aktifkanTombol(false);
        lblStatus.setText(pesan);

        new Thread(() -> {
            try {
                Thread.sleep(1000); // agar tulisan status terlihat
                tugas.jalankan();
                List<String[]> data = dao.ambilSemua();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    data.forEach(model::addRow);
                    lblStatus.setText("Berhasil. Jumlah data: " + data.size());
                    aktifkanTombol(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal");
                    aktifkanTombol(true);
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void aktifkanTombol(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnMuat.setEnabled(aktif);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormCRUD().setVisible(true));
    }
}