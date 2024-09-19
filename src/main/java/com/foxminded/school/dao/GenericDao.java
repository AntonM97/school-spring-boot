package com.foxminded.school.dao;

import java.util.List;

public interface GenericDao<T> {

    T getById(int id);

    List<T> getAll();

    void create(T type);

    void update(T type);

    void delete(T type);
    
    int countRowsInTable();
}
