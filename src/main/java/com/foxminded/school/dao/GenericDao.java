package com.foxminded.school.dao;

import java.util.List;


import org.springframework.data.repository.CrudRepository;

public interface GenericDao<T> extends CrudRepository<T, Integer> {//TODO solve the problem

    T getById(int id);

    List<T> getAll();

    void create(T type);

    void update(T type);

    void delete(T type);
}
