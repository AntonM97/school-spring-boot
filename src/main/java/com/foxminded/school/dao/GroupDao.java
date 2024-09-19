package com.foxminded.school.dao;

import java.util.List;

import com.foxminded.school.model.Group;

public interface GroupDao extends GenericDao<Group> {
    
    Group getByName(String name);

    List<Group> getGroupSmallerThanOrEqual(int studentsQuantity);
}