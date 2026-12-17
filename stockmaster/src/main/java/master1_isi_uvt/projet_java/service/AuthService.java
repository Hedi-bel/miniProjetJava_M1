package master1_isi_uvt.projet_java.service;

import master1_isi_uvt.projet_java.dao.UtilisateurDAO;
import master1_isi_uvt.projet_java.model.Utilisateur;
import master1_isi_uvt.projet_java.util.PasswordUtil;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public Utilisateur authenticate(String login, String password) throws Exception {
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        Utilisateur user = utilisateurDAO.findByLogin(login.trim());
        if (user == null || !user.isActif()) {
            return null;
        }
        String hash = PasswordUtil.sha256(password);
        if (!hash.equalsIgnoreCase(user.getMotDePasseHash())) {
            return null;
        }
        return user;
    }
}
