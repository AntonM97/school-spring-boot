package com.foxminded.school.service;

import java.util.List;

import com.foxminded.school.model.Group;

public interface GroupService {

    List<Group> getAll();
    
    Group getById(int id);
    
    void create(Group group);
    
    void update(Group group);
    
    void delete(Group group);
    
    List<Group> getGroupSmallerThan(int groupSize);
    
    boolean tableIsEmpty();
}
