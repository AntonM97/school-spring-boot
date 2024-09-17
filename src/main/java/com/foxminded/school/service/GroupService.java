package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

@Service
public class GroupService {

    private GroupDao groupDao;

    public GroupService(GroupDao groupDao) {
        this.groupDao = groupDao;
    }

    public List<Group> getGroupSmallerThan(int groupSize) {
        return groupDao.getGroupSmallerThanOrEqual(groupSize);
    }
}
