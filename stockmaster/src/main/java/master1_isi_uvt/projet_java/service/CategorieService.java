package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.CategorieDAO;
import master1_isi_uvt.projet_java.model.Categorie;

import java.util.List;

public class CategorieService {

    private final CategorieDAO dao = new CategorieDAO();

    public List<Categorie> listAll() throws Exception {
        return dao.findAll();
    }

    public List<Categorie> search(String keyword) throws Exception {
        if (keyword == null || keyword.isBlank()) {
            return dao.findAll();
        }
        return dao.search(keyword);
    }

    public void create(String libelle, String description, boolean actif) throws Exception {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellAc est obligatoire.");
        }
        Categorie c = new Categorie();
        c.setLibelle(libelle.trim());
        c.setDescription(blankToNull(description));
        c.setActif(actif);
        dao.insert(c);
    }

    public void update(int id, String libelle, String description, boolean actif) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("CatAcgorie invalide.");
        }
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellAc est obligatoire.");
        }
        Categorie c = new Categorie();
        c.setId(id);
        c.setLibelle(libelle.trim());
        c.setDescription(blankToNull(description));
        c.setActif(actif);
        dao.update(c);
    }

    public void deactivate(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("CatAcgorie invalide.");
        }
        dao.setActif(id, false);
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
