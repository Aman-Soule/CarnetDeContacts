package dao;

import java.util.List;

public interface Repository<T> {
    int add(T role);
    List<T> getAll();
    T getById(int id);
    int update(T role);
    int delete(int id);
}
