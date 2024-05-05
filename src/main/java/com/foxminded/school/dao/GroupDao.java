package com.foxminded.school.dao;

import java.util.Map;

import com.foxminded.school.model.Group;

public interface GroupDao extends GenericDao<Group> {

    public Map<Group, Integer> getGroupSmallerThan(int studentsQuantity);
}