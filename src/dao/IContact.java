package dao;

import entities.Contact;

import java.util.List;

public interface IContact extends Repository<Contact>{
    List<Contact> getAllContactsByUser(int userId);
}
