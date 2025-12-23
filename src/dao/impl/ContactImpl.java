package dao.impl;

import config.DB;
import dao.IContact;
import entities.Contact;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ContactImpl implements IContact {
    private DB db = new DB();
    private int ok;
    private ResultSet rs;

    @Override
    public int add(Contact contact) {
        //Ecriture de la requete SQL
        String sql = "INSERT INTO contacts (id,nom,email,telephone,  adresse, utilisateur_id) VALUES (NULL, ?, ?,?, ?, ?)";
        try {
            //Ouverture de la connexion et Préparation de la requete SQL
            db.initPrepar(sql);
            //Passage de valeurs
            db.getPstm().setString(1, contact.getNom());
            db.getPstm().setString(2, contact.getEmail());
            db.getPstm().setString(3, contact.getTelephone());
            db.getPstm().setString(4, contact.getAdresse());
            db.getPstm().setInt(5, contact.getUtilisateur_id());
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
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT * FROM contacts ORDER BY nom ASC";
        try{
            db.initPrepar(sql);
            rs = db.executeSelect();
            while (rs.next()){
                Contact Contact = new Contact();
                Contact.setId(rs.getInt(1));
                Contact.setNom(rs.getString("nom"));
                Contact.setEmail(rs.getString("email"));
                Contact.setTelephone(rs.getString("telephone"));
                Contact.setAdresse(rs.getString("adresse"));
                Contact.setUtilisateur_id(rs.getInt("utilisateur_id"));

                contacts.add(Contact);
            }
            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return contacts;

    }
    @Override
    public List<Contact> getAllContactsByUser(int userId) {
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT * FROM contacts WHERE utilisateur_id = ? ORDER BY nom ASC";

        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, userId);
            rs = db.executeSelect();

            while (rs.next()) {
                Contact contact = new Contact();
                contact.setId(rs.getInt("id"));
                contact.setNom(rs.getString("nom"));
                contact.setEmail(rs.getString("email"));
                contact.setTelephone(rs.getString("telephone"));
                contact.setAdresse(rs.getString("adresse"));
                contact.setUtilisateur_id(rs.getInt("utilisateur_id"));

                contacts.add(contact);
            }
            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return contacts;
    }

    @Override
    public Contact getById(int id) {
        return null;
    }

    @Override
    public int update(Contact contact) {
        String sql = "UPDATE contacts SET nom = ?, email = ?, telephone = ?, adresse = ? WHERE id = ?";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, contact.getNom());
            db.getPstm().setString(2, contact.getEmail());
            db.getPstm().setString(3, contact.getTelephone());
            db.getPstm().setString(4, contact.getAdresse());
            db.getPstm().setInt(5, contact.getId());

            ok = db.executeMaj();
            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ok;
    }

    @Override
    public int delete(int id) {
        String sql = "DELETE FROM contacts WHERE id = ?";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, id);

            ok = db.executeMaj();
            db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ok;
    }
}
