package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.StockMovementDAO;
import master1_isi_uvt.projet_java.model.StockMovement;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;

public class StockService {

    private final StockMovementDAO movementDAO = new StockMovementDAO();

    public List<StockMovement> listRecentMovements(int limit) throws Exception {
        return movementDAO.findRecent(limit);
    }

    public void applyMovement(int productId, String type, int quantity, String motif, boolean adjustmentNegative)
            throws Exception {
        applyMovement(productId, type, quantity, motif, adjustmentNegative, null);
    }

    public void applyMovement(int productId, String type, int quantity, String motif, boolean adjustmentNegative,
            Integer fournisseurId) throws Exception {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive.");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le type de mouvement est obligatoire.");
        }
        String t = type.trim().toUpperCase();
        if (!t.equals("ENTREE") && !t.equals("SORTIE") && !t.equals("AJUSTEMENT")) {
            throw new IllegalArgumentException("Type invalide.");
        }

        int delta;
        if (t.equals("ENTREE")) {
            delta = quantity;
        } else if (t.equals("SORTIE")) {
            delta = -quantity;
        } else {
            // AJUSTEMENT
            delta = adjustmentNegative ? -quantity : quantity;
        }
        if (delta == 0) {
            throw new IllegalArgumentException("Aucun ajustement à appliquer.");
        }

        String sens = delta > 0 ? "+" : "-";
        Integer linkedSupplier = ("ENTREE".equals(t) && fournisseurId != null && fournisseurId > 0) ? fournisseurId
                : null;

        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int currentStock = getCurrentStockForUpdate(conn, productId);
                int newStock = currentStock + delta;
                if (newStock < 0) {
                    throw new IllegalArgumentException("Stock insuffisant. Stock actuel: " + currentStock);
                }
                updateStock(conn, productId, newStock);

                StockMovement m = new StockMovement();
                m.setProductId(productId);
                m.setTypeMouvement(t);
                m.setSens(sens);
                m.setQuantite(quantity);
                m.setDateMouvement(LocalDateTime.now());
                m.setMotif(motif == null || motif.isBlank() ? null : motif.trim());
                m.setIdFacture(null);
                m.setIdFournisseur(linkedSupplier);
                m.setAnnule(false);
                m.setIdMouvementOrigine(null);
                movementDAO.insert(conn, m);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void reverseMovement(int movementId, String reason) throws Exception {
        if (movementId <= 0) {
            throw new IllegalArgumentException("Mouvement invalide.");
        }
        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                StockMovement orig = movementDAO.findByIdForUpdate(conn, movementId);
                if (orig == null) {
                    throw new IllegalArgumentException("Mouvement introuvable.");
                }
                if (orig.isAnnule()) {
                    throw new IllegalArgumentException("Ce mouvement a déjà été annulé.");
                }
                if (orig.getIdMouvementOrigine() != null) {
                    throw new IllegalArgumentException("Impossible d'annuler un mouvement de contre-passation.");
                }
                if (orig.getIdFacture() != null) {
                    throw new IllegalArgumentException("Impossible d'annuler un mouvement lié à une facture validée.");
                }

                String origSens = orig.getSens();
                boolean origWasPositive = !"-".equals(origSens) && !"SORTIE".equalsIgnoreCase(orig.getTypeMouvement());
                int reverseDelta = origWasPositive ? -orig.getQuantite() : orig.getQuantite();
                String reverseSens = reverseDelta > 0 ? "+" : "-";

                int currentStock = getCurrentStockForUpdate(conn, orig.getProductId());
                int newStock = currentStock + reverseDelta;
                if (newStock < 0) {
                    throw new IllegalArgumentException(
                            "Contre-passation impossible : stock résultant négatif (actuel=" + currentStock + ").");
                }
                updateStock(conn, orig.getProductId(), newStock);
                movementDAO.markCancelled(conn, movementId);

                StockMovement rev = new StockMovement();
                rev.setProductId(orig.getProductId());
                rev.setTypeMouvement("AJUSTEMENT");
                rev.setSens(reverseSens);
                rev.setQuantite(orig.getQuantite());
                rev.setDateMouvement(LocalDateTime.now());
                String suffix = (reason == null || reason.isBlank()) ? "" : " : " + reason.trim();
                rev.setMotif("Annulation mvt #" + movementId + suffix);
                rev.setIdFacture(null);
                rev.setIdFournisseur(null);
                rev.setAnnule(false);
                rev.setIdMouvementOrigine(movementId);
                movementDAO.insert(conn, rev);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int getCurrentStockForUpdate(Connection conn, int productId) throws Exception {
        String sql = "SELECT quantite_stock FROM produit WHERE id_produit = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Produit introuvable.");
                }
                return rs.getInt("quantite_stock");
            }
        }
    }

    private void updateStock(Connection conn, int productId, int newStock) throws Exception {
        String sql = "UPDATE produit SET quantite_stock = ? WHERE id_produit = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }
}
