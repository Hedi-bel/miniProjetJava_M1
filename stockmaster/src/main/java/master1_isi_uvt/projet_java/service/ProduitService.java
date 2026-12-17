package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.ProduitDAO;
import master1_isi_uvt.projet_java.model.Produit;

import java.math.BigDecimal;
import java.util.List;

public class ProduitService {

    private final ProduitDAO dao = new ProduitDAO();

    public List<Produit> listAll() throws Exception {
        return dao.findAllWithCategory();
    }

    public List<Produit> search(String keyword) throws Exception {
        if (keyword == null || keyword.isBlank()) {
            return dao.findAllWithCategory();
        }
        return dao.search(keyword);
    }

    public List<Produit> listLowStock() throws Exception {
        return dao.findLowStock();
    }

    public Produit getById(int id) throws Exception {
        return dao.findById(id);
    }

    public void create(String reference, String nom, String description, int idCategorie,
                       BigDecimal prixAchat, BigDecimal prixVente, int seuilAlerte, boolean actif) throws Exception {
        validate(reference, nom, idCategorie, prixAchat, prixVente, seuilAlerte);
        String ref = reference.trim();
        if (dao.existsByReference(ref)) {
            throw new IllegalArgumentException("Cette reference existe deja.");
        }
        Produit p = new Produit();
        p.setReference(ref);
        p.setNom(nom.trim());
        p.setDescription(blankToNull(description));
        p.setIdCategorie(idCategorie);
        p.setPrixAchat(prixAchat);
        p.setPrixVente(prixVente);
        p.setQuantiteStock(0); // stock initial via mouvement
        p.setSeuilAlerte(seuilAlerte);
        p.setActif(actif);
        dao.insert(p);
    }

    public void update(int id, String reference, String nom, String description, int idCategorie,
                       BigDecimal prixAchat, BigDecimal prixVente, int seuilAlerte, boolean actif) throws Exception {
        if (id <= 0) throw new IllegalArgumentException("Produit invalide.");
        validate(reference, nom, idCategorie, prixAchat, prixVente, seuilAlerte);
        String ref = reference.trim();
        if (dao.existsByReferenceExcludingId(ref, id)) {
            throw new IllegalArgumentException("Cette reference existe deja.");
        }
        Produit p = new Produit();
        p.setId(id);
        p.setReference(ref);
        p.setNom(nom.trim());
        p.setDescription(blankToNull(description));
        p.setIdCategorie(idCategorie);
        p.setPrixAchat(prixAchat);
        p.setPrixVente(prixVente);
        p.setSeuilAlerte(seuilAlerte);
        p.setActif(actif);
        dao.update(p);
    }

    public void deactivate(int id) throws Exception {
        if (id <= 0) throw new IllegalArgumentException("Produit invalide.");
        dao.setActif(id, false);
    }

    private void validate(String reference, String nom, int idCategorie,
                          BigDecimal prixAchat, BigDecimal prixVente, int seuilAlerte) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La reference est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (idCategorie <= 0) {
            throw new IllegalArgumentException("La categorie est obligatoire.");
        }
        if (prixAchat == null || prixAchat.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix d'achat doit etre >= 0.");
        }
        if (prixVente == null || prixVente.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix de vente doit etre >= 0.");
        }
        if (seuilAlerte < 0) {
            throw new IllegalArgumentException("Le seuil d'alerte doit etre >= 0.");
        }
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
