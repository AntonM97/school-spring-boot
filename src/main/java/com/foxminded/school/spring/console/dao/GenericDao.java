package com.foxminded.school.spring.console.dao;

import java.util.List;

public interface GenericDao<T> {

    List<T> getAll();

    void create(T type);

    void update(T type);

    void delete(T type);
}
