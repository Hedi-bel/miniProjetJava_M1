package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.FournisseurDAO;
import master1_isi_uvt.projet_java.model.Fournisseur;

import java.util.List;

public class FournisseurService {

    private final FournisseurDAO dao = new FournisseurDAO();

    public List<Fournisseur> listAll() throws Exception {
        return dao.findAll();
    }

    public void create(String nom, String telephone, String email, String adresse) throws Exception {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        Fournisseur f = new Fournisseur();
        f.setNom(nom.trim());
        f.setTelephone(blankToNull(telephone));
        f.setEmail(blankToNull(email));
        f.setAdresse(blankToNull(adresse));
        dao.insert(f);
    }

    public void update(int id, String nom, String telephone, String email, String adresse) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Fournisseur invalide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        Fournisseur f = new Fournisseur();
        f.setId(id);
        f.setNom(nom.trim());
        f.setTelephone(blankToNull(telephone));
        f.setEmail(blankToNull(email));
        f.setAdresse(blankToNull(adresse));
        dao.update(f);
    }

    public List<Fournisseur> search(String query) throws Exception {
        if (query == null || query.isBlank()) {
            return dao.findAll();
        }
        return dao.search(query);
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
