package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Client;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> findAll() throws Exception {
        String sql = "SELECT id_client, nom, telephone, email, adresse FROM client ORDER BY nom";
        List<Client> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client c = new Client();
                c.setId(rs.getInt("id_client"));
                c.setNom(rs.getString("nom"));
                c.setTelephone(rs.getString("telephone"));
                c.setEmail(rs.getString("email"));
                c.setAdresse(rs.getString("adresse"));
                list.add(c);
            }
        }
        return list;
    }

    public int countAll() throws Exception {
        String sql = "SELECT COUNT(*) FROM client";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insert(Client c) throws Exception {
        String sql = "INSERT INTO client (nom, telephone, email, adresse) VALUES (?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getAdresse());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Client c) throws Exception {
        String sql = "UPDATE client SET nom = ?, telephone = ?, email = ?, adresse = ? WHERE id_client = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getAdresse());
            ps.setInt(5, c.getId());
            ps.executeUpdate();
        }
    }

    public List<Client> search(String query) throws Exception {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = "SELECT id_client, nom, telephone, email, adresse FROM client "
                + "WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom";
        List<Client> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Client c = new Client();
                    c.setId(rs.getInt("id_client"));
                    c.setNom(rs.getString("nom"));
                    c.setTelephone(rs.getString("telephone"));
                    c.setEmail(rs.getString("email"));
                    c.setAdresse(rs.getString("adresse"));
                    list.add(c);
                }
            }
        }
        return list;
    }
}
