package dao.impl;

import config.DB;
import dao.IUser;
import entities.User;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserImpl implements IUser {
    private DB db = new DB();
    private int ok;
    private ResultSet rs;

    @Override
    public int add(User user) {
        //Ecriture de la requete SQL
        String sql = "INSERT INTO utilisateurs (id,nom,email, mot_de_passe, role) VALUES (NULL, ?, ?, ?, ?)";
        try {
            //Ouverture de la connexion et Préparation de la requete SQL
            db.initPrepar(sql);
            //Passage de valeurs
            db.getPstm().setString(1, user.getNom());
            db.getPstm().setString(2, user.getEmail());
            db.getPstm().setString(3, user.getMot_de_passe());
            db.getPstm().setString(4, user.getRole());
            //Exécution de la requete
            ok = db.executeMaj();
            //Fermeture de la connexion
            db.closeConnection();
        }catch (Exception e){
            e.printStackTrace();
        }
        return ok;
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom ASC";
        try{
            db.initPrepar(sql);
            rs = db.executeSelect();
            while (rs.next()){
                User User = new User();
                User.setId(rs.getInt(1));
                User.setNom(rs.getString("nom"));
                User.setEmail(rs.getString(3));
                User.setRole(rs.getString("role"));

                users.add(User);
            }
            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public User getById(int id) {
        return null;
    }

    @Override
    public int update(User user) {
        return 0;
    }

    @Override
    public int delete(int id) {
        return 0;
    }

    @Override
    public User login(String email, String password) {
        User user = null;
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND mot_de_passe = ?";

        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, email);
            db.getPstm().setString(2, password);

            rs = db.executeSelect();

            if (rs.next()) {
                user = new User();
                user.setId(rs.getInt("id"));
                user.setNom(rs.getString("nom"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                // Note: Ne pas renvoyer le mot de passe pour des raisons de sécurité
            }

            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return user; // Retourne null si l'utilisateur n'est pas trouvé
    }
}
