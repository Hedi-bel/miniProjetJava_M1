package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Categorie;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public List<Categorie> findAll() throws Exception {
        String sql = "SELECT id_categorie, libelle, description, actif FROM categorie ORDER BY libelle";
        List<Categorie> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categorie c = new Categorie();
                c.setId(rs.getInt("id_categorie"));
                c.setLibelle(rs.getString("libelle"));
                c.setDescription(rs.getString("description"));
                c.setActif(rs.getBoolean("actif"));
                list.add(c);
            }
        }
        return list;
    }

    public List<Categorie> search(String keyword) throws Exception {
        String sql = "SELECT id_categorie, libelle, description, actif FROM categorie "
                + "WHERE libelle LIKE ? OR description LIKE ? ORDER BY libelle";
        List<Categorie> list = new ArrayList<>();
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categorie c = new Categorie();
                    c.setId(rs.getInt("id_categorie"));
                    c.setLibelle(rs.getString("libelle"));
                    c.setDescription(rs.getString("description"));
                    c.setActif(rs.getBoolean("actif"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void insert(Categorie c) throws Exception {
        String sql = "INSERT INTO categorie (libelle, description, actif) VALUES (?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getLibelle());
            ps.setString(2, c.getDescription());
            ps.setBoolean(3, c.isActif());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Categorie c) throws Exception {
        String sql = "UPDATE categorie SET libelle = ?, description = ?, actif = ? WHERE id_categorie = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getLibelle());
            ps.setString(2, c.getDescription());
            ps.setBoolean(3, c.isActif());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void setActif(int id, boolean actif) throws Exception {
        String sql = "UPDATE categorie SET actif = ? WHERE id_categorie = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
