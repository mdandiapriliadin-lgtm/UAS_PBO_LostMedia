package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.MediaArsip;

public class MediaArsipDAO {

    // CREATE
    public boolean insert(MediaArsip media) throws SQLException {
        String sql = "INSERT INTO arsip_media "
                + "(judul, kategori, tahun_rilis, sumber_jejak, lokasi_fisik, url_referensi, status_arsip, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, media.getJudul());
            ps.setString(2, media.getKategori());
            ps.setInt(3, media.getTahunRilis());
            ps.setString(4, media.getSumberJejak());
            ps.setString(5, media.getLokasiFisik());
            ps.setString(6, media.getUrlReferensi());
            ps.setString(7, media.getStatusArsip());
            ps.setString(8, media.getCatatan());
            return ps.executeUpdate() > 0;
        }
    }

    // READ (semua data + pencarian & filter opsional)
    public List<MediaArsip> findAll(String keyword, String statusFilter) throws SQLException {
        List<MediaArsip> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, judul, kategori, tahun_rilis, sumber_jejak, lokasi_fisik, url_referensi, status_arsip, catatan "
                + "FROM arsip_media WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (judul LIKE ? OR sumber_jejak LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }

        if (statusFilter != null && !statusFilter.equals("Semua") && !statusFilter.trim().isEmpty()) {
            sql.append(" AND status_arsip = ?");
            params.add(statusFilter.trim());
        }

        sql.append(" ORDER BY id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MediaArsip media = new MediaArsip(
                            rs.getInt("id"),
                            rs.getString("judul"),
                            rs.getString("kategori"),
                            rs.getInt("tahun_rilis"),
                            rs.getString("sumber_jejak"),
                            rs.getString("lokasi_fisik"),
                            rs.getString("url_referensi"),
                            rs.getString("status_arsip"),
                            rs.getString("catatan")
                    );
                    list.add(media);
                }
            }
        }
        return list;
    }

    // UPDATE
    public boolean update(MediaArsip media) throws SQLException {
        String sql = "UPDATE arsip_media SET "
                + "judul = ?, kategori = ?, tahun_rilis = ?, sumber_jejak = ?, "
                + "lokasi_fisik = ?, url_referensi = ?, status_arsip = ?, catatan = ? "
                + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, media.getJudul());
            ps.setString(2, media.getKategori());
            ps.setInt(3, media.getTahunRilis());
            ps.setString(4, media.getSumberJejak());
            ps.setString(5, media.getLokasiFisik());
            ps.setString(6, media.getUrlReferensi());
            ps.setString(7, media.getStatusArsip());
            ps.setString(8, media.getCatatan());
            ps.setInt(9, media.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM arsip_media WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}