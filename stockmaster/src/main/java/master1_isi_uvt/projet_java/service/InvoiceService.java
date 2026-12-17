package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.StockMovementDAO;
import master1_isi_uvt.projet_java.model.Invoice;
import master1_isi_uvt.projet_java.model.InvoiceLine;
import master1_isi_uvt.projet_java.util.Db;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class InvoiceService {

    private static final BigDecimal TVA_RATE = new BigDecimal("0.19"); // 19% (example)
    private final StockMovementDAO movementDAO = new StockMovementDAO();

    public void validateAndSave(int clientId, List<InvoiceLine> draftLines) throws Exception {
        if (draftLines == null || draftLines.isEmpty()) {
            throw new IllegalArgumentException("La facture doit contenir au moins une ligne.");
        }
        if (clientId <= 0) {
            throw new IllegalArgumentException("Le client est obligatoire.");
        }

        // Compute totals
        BigDecimal totalHt = BigDecimal.ZERO;
        for (InvoiceLine l : draftLines) {
            if (l.getProductId() == null || l.getProductId() <= 0) {
                throw new IllegalArgumentException("Produit invalide dans une ligne.");
            }
            if (l.getQuantite() <= 0) {
                throw new IllegalArgumentException("La quantité doit être > 0.");
            }
            if (l.getPrixUnitaire() == null || l.getPrixUnitaire().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Prix unitaire invalide.");
            }
            BigDecimal lineAmount = l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite()))
                    .setScale(2, RoundingMode.HALF_UP);
            l.setMontantLigne(lineAmount);
            totalHt = totalHt.add(lineAmount);
        }
        totalHt = totalHt.setScale(2, RoundingMode.HALF_UP);
        BigDecimal montantTva = totalHt.multiply(TVA_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalTtc = totalHt.add(montantTva).setScale(2, RoundingMode.HALF_UP);

        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Validate products and stock (lock rows)
                for (InvoiceLine l : draftLines) {
                    validateProductAndLockStock(conn, l.getProductId(), l.getQuantite());
                }

                // Insert invoice header
                String numero = "FAC-" + System.currentTimeMillis();
                int invoiceId;
                String insInv = "INSERT INTO facture (numero_facture, date_facture, id_client, total_ht, montant_tva, total_ttc, statut) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'VALIDEE')";
                try (PreparedStatement ps = conn.prepareStatement(insInv, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, numero);
                    ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setInt(3, clientId);
                    ps.setBigDecimal(4, totalHt);
                    ps.setBigDecimal(5, montantTva);
                    ps.setBigDecimal(6, totalTtc);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new Exception("Impossible de récupérer l'ID de facture.");
                        }
                        invoiceId = keys.getInt(1);
                    }
                }

                // Insert lines and decrement stock + movements
                String insLine = "INSERT INTO ligne_facture (id_facture, id_produit, quantite, prix_unitaire, montant_ligne) VALUES (?, ?, ?, ?, ?)";
                String updStock = "UPDATE produit SET quantite_stock = quantite_stock - ? WHERE id_produit = ?";
                for (InvoiceLine l : draftLines) {
                    try (PreparedStatement ps = conn.prepareStatement(insLine)) {
                        ps.setInt(1, invoiceId);
                        ps.setInt(2, l.getProductId());
                        ps.setInt(3, l.getQuantite());
                        ps.setBigDecimal(4, l.getPrixUnitaire().setScale(2, RoundingMode.HALF_UP));
                        ps.setBigDecimal(5, l.getMontantLigne());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(updStock)) {
                        ps.setInt(1, l.getQuantite());
                        ps.setInt(2, l.getProductId());
                        ps.executeUpdate();
                    }
                    // movement SORTIE
                    var m = new master1_isi_uvt.projet_java.model.StockMovement();
                    m.setProductId(l.getProductId());
                    m.setTypeMouvement("SORTIE");
                    m.setSens("-");
                    m.setQuantite(l.getQuantite());
                    m.setDateMouvement(LocalDateTime.now());
                    m.setMotif("Vente facture " + numero);
                    m.setIdFacture(invoiceId);
                    movementDAO.insert(conn, m);
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void validateProductAndLockStock(Connection conn, int productId, int qty) throws Exception {
        String sql = "SELECT nom, actif, quantite_stock FROM produit WHERE id_produit = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Produit introuvable (id=" + productId + ").");
                }
                boolean actif = rs.getBoolean("actif");
                int stock = rs.getInt("quantite_stock");
                if (!actif) {
                    throw new IllegalArgumentException("Produit inactif: " + rs.getString("nom"));
                }
                if (stock < qty) {
                    throw new IllegalArgumentException("Stock insuffisant pour " + rs.getString("nom") + " (dispo=" + stock + ").");
                }
            }
        }
    }
}
