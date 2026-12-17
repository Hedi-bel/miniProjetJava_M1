package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.StockMovement;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StockMovementDAO {

    public void insert(Connection conn, StockMovement m) throws Exception {
        String sql = "INSERT INTO mouvement_stock (id_produit, type_mouvement, sens, quantite, date_mouvement, motif, id_facture, id_fournisseur, annule, id_mouvement_origine) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getProductId());
            ps.setString(2, m.getTypeMouvement());
            ps.setString(3, m.getSens() == null ? "+" : m.getSens());
            ps.setInt(4, m.getQuantite());
            ps.setTimestamp(5, Timestamp.valueOf(m.getDateMouvement()));
            ps.setString(6, m.getMotif());
            if (m.getIdFacture() == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, m.getIdFacture());
            }
            if (m.getIdFournisseur() == null) {
                ps.setNull(8, java.sql.Types.INTEGER);
            } else {
                ps.setInt(8, m.getIdFournisseur());
            }
            ps.setBoolean(9, m.isAnnule());
            if (m.getIdMouvementOrigine() == null) {
                ps.setNull(10, java.sql.Types.INTEGER);
            } else {
                ps.setInt(10, m.getIdMouvementOrigine());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<StockMovement> findRecent(int limit) throws Exception {
        String sql = "SELECT m.id_mouvement, m.id_produit, p.reference, p.nom, m.type_mouvement, m.sens, m.quantite, "
                + "m.date_mouvement, m.motif, m.id_facture, m.id_fournisseur, f.nom AS fournisseur_nom, "
                + "m.annule, m.id_mouvement_origine "
                + "FROM mouvement_stock m "
                + "JOIN produit p ON m.id_produit = p.id_produit "
                + "LEFT JOIN fournisseur f ON m.id_fournisseur = f.id_fournisseur "
                + "ORDER BY m.date_mouvement DESC, m.id_mouvement DESC LIMIT ?";
        List<StockMovement> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs, true));
                }
            }
        }
        return list;
    }

    public StockMovement findByIdForUpdate(Connection conn, int movementId) throws Exception {
        String sql = "SELECT id_mouvement, id_produit, type_mouvement, sens, quantite, date_mouvement, "
                + "motif, id_facture, id_fournisseur, annule, id_mouvement_origine "
                + "FROM mouvement_stock WHERE id_mouvement = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs, false);
            }
        }
    }

    public void markCancelled(Connection conn, int movementId) throws Exception {
        String sql = "UPDATE mouvement_stock SET annule = 1 WHERE id_mouvement = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movementId);
            ps.executeUpdate();
        }
    }

    private StockMovement mapRow(ResultSet rs, boolean withJoins) throws Exception {
        StockMovement m = new StockMovement();
        m.setId(rs.getInt("id_mouvement"));
        m.setProductId(rs.getInt("id_produit"));
        if (withJoins) {
            m.setProductRef(rs.getString("reference"));
            m.setProductName(rs.getString("nom"));
            m.setFournisseurNom(rs.getString("fournisseur_nom"));
        }
        m.setTypeMouvement(rs.getString("type_mouvement"));
        m.setSens(rs.getString("sens"));
        m.setQuantite(rs.getInt("quantite"));
        Timestamp ts = rs.getTimestamp("date_mouvement");
        m.setDateMouvement(ts == null ? null : ts.toLocalDateTime());
        m.setMotif(rs.getString("motif"));
        int inv = rs.getInt("id_facture");
        m.setIdFacture(rs.wasNull() ? null : inv);
        int four = rs.getInt("id_fournisseur");
        m.setIdFournisseur(rs.wasNull() ? null : four);
        m.setAnnule(rs.getBoolean("annule"));
        int orig = rs.getInt("id_mouvement_origine");
        m.setIdMouvementOrigine(rs.wasNull() ? null : orig);
        return m;
    }
}
