package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.ClientDAO;
import master1_isi_uvt.projet_java.model.Client;

import java.util.List;

public class ClientService {

    private final ClientDAO dao = new ClientDAO();

    public List<Client> listAll() throws Exception {
        return dao.findAll();
    }

    public void create(String nom, String telephone, String email, String adresse) throws Exception {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        Client c = new Client();
        c.setNom(nom.trim());
        c.setTelephone(blankToNull(telephone));
        c.setEmail(blankToNull(email));
        c.setAdresse(blankToNull(adresse));
        dao.insert(c);
    }

    public void update(int id, String nom, String telephone, String email, String adresse) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Client invalide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        Client c = new Client();
        c.setId(id);
        c.setNom(nom.trim());
        c.setTelephone(blankToNull(telephone));
        c.setEmail(blankToNull(email));
        c.setAdresse(blankToNull(adresse));
        dao.update(c);
    }

    public List<Client> search(String query) throws Exception {
        if (query == null || query.isBlank()) {
            return dao.findAll();
        }
        return dao.search(query);
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
