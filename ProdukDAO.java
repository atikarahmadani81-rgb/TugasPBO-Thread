import java.sql.*;
import java.util.*;

public class ProdukDAO {

    // CREATE (tambah)
    public void tambah(String kode, String nama, String harga) throws SQLException {
        ubahData("INSERT INTO produk_latihan (kode, nama, harga) VALUES (?, ?, ?)", kode, nama, harga);
    }

    // READ (lihat)
    public List<String[]> ambilSemua() throws SQLException {
        List<String[]> daftar = new ArrayList<>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT kode, nama, harga FROM produk_latihan ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new String[]{rs.getString("kode"), rs.getString("nama"), rs.getString("harga")});
            }
        }
        return daftar;
    }

    // UPDATE (ubah)
    public void ubah(String kode, String nama, String harga) throws SQLException {
        ubahData("UPDATE produk_latihan SET nama = ?, harga = ? WHERE kode = ?", nama, harga, kode);
    }

    // DELETE (hapus)
    public void hapus(String kode) throws SQLException {
        ubahData("DELETE FROM produk_latihan WHERE kode = ?", kode);
    }

    // Transaction: commit jika berhasil, rollback jika gagal
    private void ubahData(String sql, String... nilai) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < nilai.length; i++) {
                    ps.setString(i + 1, nilai[i]);
                }
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Data tidak ditemukan.");
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}