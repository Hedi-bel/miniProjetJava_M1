package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Produit;
import master1_isi_uvt.projet_java.util.Db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    private static final String BASE_SELECT = "SELECT p.id_produit, p.reference, p.nom, p.description, p.id_categorie, c.libelle AS cat_libelle, "
            + "p.prix_achat, p.prix_vente, p.quantite_stock, p.seuil_alerte, p.actif "
            + "FROM produit p JOIN categorie c ON p.id_categorie = c.id_categorie ";

    public List<Produit> findAllWithCategory() throws Exception {
        String sql = BASE_SELECT + "ORDER BY p.nom";
        List<Produit> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Produit> search(String keyword) throws Exception {
        String sql = BASE_SELECT + "WHERE p.reference LIKE ? OR p.nom LIKE ? ORDER BY p.nom";
        List<Produit> list = new ArrayList<>();
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Produit findById(int id) throws Exception {
        String sql = BASE_SELECT + "WHERE p.id_produit = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public int countActive() throws Exception {
        String sql = "SELECT COUNT(*) FROM produit WHERE actif = 1";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public List<Produit> findLowStock() throws Exception {
        String sql = BASE_SELECT + "WHERE p.actif = 1 AND p.quantite_stock <= p.seuil_alerte ORDER BY p.quantite_stock ASC";
        List<Produit> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean existsByReference(String reference) throws Exception {
        String sql = "SELECT 1 FROM produit WHERE reference = ? LIMIT 1";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByReferenceExcludingId(String reference, int id) throws Exception {
        String sql = "SELECT 1 FROM produit WHERE reference = ? AND id_produit <> ? LIMIT 1";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Produit p) throws Exception {
        String sql = "INSERT INTO produit (reference, nom, description, id_categorie, prix_achat, prix_vente, quantite_stock, seuil_alerte, actif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getDescription());
            ps.setInt(4, p.getIdCategorie());
            ps.setBigDecimal(5, p.getPrixAchat());
            ps.setBigDecimal(6, p.getPrixVente());
            ps.setInt(7, 0); // initial stock must be set via stock movement
            ps.setInt(8, p.getSeuilAlerte());
            ps.setBoolean(9, p.isActif());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Produit p) throws Exception {
        String sql = "UPDATE produit SET reference = ?, nom = ?, description = ?, id_categorie = ?, prix_achat = ?, prix_vente = ?, seuil_alerte = ?, actif = ? "
                + "WHERE id_produit = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getDescription());
            ps.setInt(4, p.getIdCategorie());
            ps.setBigDecimal(5, p.getPrixAchat());
            ps.setBigDecimal(6, p.getPrixVente());
            ps.setInt(7, p.getSeuilAlerte());
            ps.setBoolean(8, p.isActif());
            ps.setInt(9, p.getId());
            ps.executeUpdate();
        }
    }

    public void setActif(int id, boolean actif) throws Exception {
        String sql = "UPDATE produit SET actif = ? WHERE id_produit = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Produit mapRow(ResultSet rs) throws Exception {
        Produit p = new Produit();
        p.setId(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setIdCategorie(rs.getInt("id_categorie"));
        p.setCategorieLibelle(rs.getString("cat_libelle"));
        p.setPrixAchat(rs.getBigDecimal("prix_achat"));
        p.setPrixVente(rs.getBigDecimal("prix_vente"));
        p.setQuantiteStock(rs.getInt("quantite_stock"));
        p.setSeuilAlerte(rs.getInt("seuil_alerte"));
        p.setActif(rs.getBoolean("actif"));
        return p;
    }
}
