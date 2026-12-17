package master1_isi_uvt.projet_java.dao;

import master1_isi_uvt.projet_java.model.Utilisateur;
import master1_isi_uvt.projet_java.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UtilisateurDAO {

    public Utilisateur findByLogin(String login) throws Exception {
        String sql = "SELECT id_utilisateur, login, mot_de_passe_hash, role, actif "
                + "FROM utilisateur WHERE login = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Utilisateur u = new Utilisateur();
                u.setId(rs.getInt("id_utilisateur"));
                u.setLogin(rs.getString("login"));
                u.setMotDePasseHash(rs.getString("mot_de_passe_hash"));
                u.setRole(rs.getString("role"));
                u.setActif(rs.getBoolean("actif"));
                return u;
            }
        }
    }
}
