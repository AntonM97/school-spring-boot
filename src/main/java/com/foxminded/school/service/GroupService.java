package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

@Service
public class GroupService {
    
    private RandomGenerator generator;
    private GroupDao groupDao;

    public GroupService(RandomGenerator generator, GroupDao groupDao) {
        this.generator = generator;
        this.groupDao = groupDao;
    }
    
    public void generateGroups(int quantity) {
        List<Group> groups = generator.generateGroups(quantity);
        groups.forEach(groupDao::create);
    }
}
