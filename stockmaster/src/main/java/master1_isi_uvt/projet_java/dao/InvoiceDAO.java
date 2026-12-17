package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Invoice;
import master1_isi_uvt.projet_java.model.InvoiceLine;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public List<Invoice> findAllSummaries() throws Exception {
        String sql = "SELECT f.id_facture, f.numero_facture, f.date_facture, f.id_client, c.nom AS client_nom, "
                + "f.total_ht, f.montant_tva, f.total_ttc, f.statut "
                + "FROM facture f JOIN client c ON f.id_client = c.id_client ORDER BY f.date_facture DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Invoice f = new Invoice();
                f.setId(rs.getInt("id_facture"));
                f.setNumeroFacture(rs.getString("numero_facture"));
                Timestamp ts = rs.getTimestamp("date_facture");
                f.setDateFacture(ts == null ? null : ts.toLocalDateTime());
                f.setClientId(rs.getInt("id_client"));
                f.setClientName(rs.getString("client_nom"));
                f.setTotalHt(rs.getBigDecimal("total_ht"));
                f.setMontantTva(rs.getBigDecimal("montant_tva"));
                f.setTotalTtc(rs.getBigDecimal("total_ttc"));
                f.setStatut(rs.getString("statut"));
                list.add(f);
            }
        }
        return list;
    }

    public int countAll() throws Exception {
        String sql = "SELECT COUNT(*) FROM facture";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public java.math.BigDecimal sumSalesBetween(java.time.LocalDateTime start, java.time.LocalDateTime end) throws Exception {
        String sql = "SELECT COALESCE(SUM(total_ttc), 0) FROM facture "
                + "WHERE statut = 'VALIDEE' AND date_facture BETWEEN ? AND ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start));
            ps.setTimestamp(2, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                java.math.BigDecimal res = rs.getBigDecimal(1);
                return res == null ? java.math.BigDecimal.ZERO : res;
            }
        }
    }

    public Invoice findByIdWithLines(int invoiceId) throws Exception {
        Invoice inv = null;
        String headSql = "SELECT f.id_facture, f.numero_facture, f.date_facture, f.id_client, c.nom AS client_nom, "
                + "f.total_ht, f.montant_tva, f.total_ttc, f.statut "
                + "FROM facture f JOIN client c ON f.id_client = c.id_client WHERE f.id_facture = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(headSql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    inv = new Invoice();
                    inv.setId(rs.getInt("id_facture"));
                    inv.setNumeroFacture(rs.getString("numero_facture"));
                    Timestamp ts = rs.getTimestamp("date_facture");
                    inv.setDateFacture(ts == null ? null : ts.toLocalDateTime());
                    inv.setClientId(rs.getInt("id_client"));
                    inv.setClientName(rs.getString("client_nom"));
                    inv.setTotalHt(rs.getBigDecimal("total_ht"));
                    inv.setMontantTva(rs.getBigDecimal("montant_tva"));
                    inv.setTotalTtc(rs.getBigDecimal("total_ttc"));
                    inv.setStatut(rs.getString("statut"));
                }
            }
            if (inv == null) return null;
            String lineSql = "SELECT l.id_ligne, l.id_produit, p.reference, p.nom, l.quantite, l.prix_unitaire, l.montant_ligne "
                    + "FROM ligne_facture l JOIN produit p ON l.id_produit = p.id_produit WHERE l.id_facture = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(lineSql)) {
                ps2.setInt(1, invoiceId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) {
                        InvoiceLine line = new InvoiceLine();
                        line.setId(rs2.getInt("id_ligne"));
                        line.setProductId(rs2.getInt("id_produit"));
                        line.setProductRef(rs2.getString("reference"));
                        line.setProductName(rs2.getString("nom"));
                        line.setQuantite(rs2.getInt("quantite"));
                        line.setPrixUnitaire(rs2.getBigDecimal("prix_unitaire"));
                        line.setMontantLigne(rs2.getBigDecimal("montant_ligne"));
                        inv.getLines().add(line);
                    }
                }
            }
        }
        return inv;
    }
}
