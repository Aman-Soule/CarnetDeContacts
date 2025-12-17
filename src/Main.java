import config.DB;
import dao.IUser;
import dao.impl.UserImpl;

import entities.User;

import java.util.List;


public class Main {
    public static void main(String[] args) {
        IUser utilisateur = new UserImpl();

//        User user = new User();
//
//        user.setNom("Aman");
//        user.setEmail("aman@gmail.com");
//        user.setMot_de_passe("123456");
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
            System.out.println("Nom : " + User.getNom() + " Email : " + User.getEmail());
        }
    }
}