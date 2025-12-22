import config.DB;
import dao.IContact;
import dao.IUser;
import dao.impl.ContactImpl;
import dao.impl.UserImpl;

import entities.Contact;
import entities.User;

import java.util.List;


public class Main {
    public static void main(String[] args) {
        IUser utilisateur = new UserImpl();

//        User user = new User();
//
//        user.setNom("Kevin");
//        user.setEmail("kev@gmail.com");
//        user.setMot_de_passe("passer123");
//
//        int ok = utilisateur.add(user);
//
//        if(ok == 1){
//            System.out.println("Ajout d'utilisateur avec succes!");
//        }
//        else{
//            System.out.println("Ajout d'utilisateur avec failure!");
//        }


        List<User> Users = utilisateur.getAll();
        for (User User : Users) {
            System.out.println("ID : " + User.getId() + " Nom : " + User.getNom() + " Email : " + User.getEmail() + " Role : " + User.getRole());
        }



        IContact contact = new ContactImpl();

        Contact contact1 = new Contact();

        contact1.setId(1);
        contact1.setNom("Amir Ali");
        contact1.setEmail("amir@gmail.com");
        contact1.setTelephone("987654321");
        contact1.setAdresse("Moroni, Comores");
        contact1.setUtilisateur_id(1);

        int ok = contact.add(contact1);
        if (ok == 1) {
            System.out.println("Contact added successfully");
        }
        else {
            System.out.println("Contact not added successfully");
        }

        List<Contact> Contacts = contact.getAll();

        for (Contact Contact : Contacts) {
            System.out.println("Id : "+ Contact.getId() + " Nom : "+ Contact.getNom() + "Email : "+ Contact.getEmail() + "Adresse : "+ Contact.getAdresse()+ "telephone : "+ Contact.getTelephone());
        }

    }
}