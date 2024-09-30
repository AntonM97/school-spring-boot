package com.foxminded.school.dao;

import java.util.List;

import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

public interface GroupDao extends GenericDao<Group> {
    
    Group getByName(String name);

    List<Group> getGroupSmallerThanOrEqual(int studentsQuantity);
    
    int addStudentToGroup(Student student);
}