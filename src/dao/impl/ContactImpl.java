package dao.impl;

import config.DB;
import dao.IContact;
import entities.Contact;

import java.sql.ResultSet;
import java.util.List;

public class ContactImpl implements IContact {
    private DB db = new DB();
    private int ok;
    private ResultSet rs;

    @Override
    public int add(Contact contact) {
        //Ecriture de la requete SQL
        String sql = "INSERT INTO contacts (id,nom,email, adresse, utilisateurs_id) VALUES (NULL, ?, ?, ?, ?)";
        try {
            //Ouverture de la connexion et Préparation de la requete SQL
            db.initPrepar(sql);
            //Passage de valeurs
            db.getPstm().setString(1, contact.getNom());
            db.getPstm().setString(2, contact.getEmail());
            db.getPstm().setString(3, contact.getAdresse());
            db.getPstm().setInt(4, contact.getUtilisateur_id());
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
    public List<Contact> getAll() {
        return List.of();
    }

    @Override
    public Contact getById(int id) {
        return null;
    }

    @Override
    public int update(Contact contact) {
        return 0;
    }

    @Override
    public int delete(int id) {
        return 0;
    }
}
