package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Fournisseur;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    public List<Fournisseur> findAll() throws Exception {
        String sql = "SELECT id_fournisseur, nom, telephone, email, adresse FROM fournisseur ORDER BY nom";
        List<Fournisseur> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Fournisseur f = new Fournisseur();
                f.setId(rs.getInt("id_fournisseur"));
                f.setNom(rs.getString("nom"));
                f.setTelephone(rs.getString("telephone"));
                f.setEmail(rs.getString("email"));
                f.setAdresse(rs.getString("adresse"));
                list.add(f);
            }
        }
        return list;
    }

    public void insert(Fournisseur f) throws Exception {
        String sql = "INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES (?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    f.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Fournisseur f) throws Exception {
        String sql = "UPDATE fournisseur SET nom = ?, telephone = ?, email = ?, adresse = ? WHERE id_fournisseur = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.setInt(5, f.getId());
            ps.executeUpdate();
        }
    }

    public List<Fournisseur> search(String query) throws Exception {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = "SELECT id_fournisseur, nom, telephone, email, adresse FROM fournisseur "
                + "WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom";
        List<Fournisseur> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Fournisseur f = new Fournisseur();
                    f.setId(rs.getInt("id_fournisseur"));
                    f.setNom(rs.getString("nom"));
                    f.setTelephone(rs.getString("telephone"));
                    f.setEmail(rs.getString("email"));
                    f.setAdresse(rs.getString("adresse"));
                    list.add(f);
                }
            }
        }
        return list;
    }
}
