package dao;

import entities.User;

public interface IUser extends Repository<User>{
    User login(String email, String password);

}
