package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Group;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class GroupService {

    private GroupDao groupDao;

    public GroupService(GroupDao groupDao) {
        this.groupDao = groupDao;
    }

    public List<Group> getAll() {
        return groupDao.getAll();
    }

    public Group getById(int id) {
        return groupDao.getById(id);
    }

    public void create(Group group) {
        checkUniqueness(group);
        groupDao.create(group);
    }

    public void update(Group group) {
        checkUniqueness(group);
        groupDao.update(group);
    }

    public void delete(Group group) {
        groupDao.delete(group);
    }

    public List<Group> getGroupsSmallerThan(int groupSize) {
        log.trace("GroupService.getGroupSmallerThan(" + groupSize + ")");
        return groupDao.getGroupSmallerThanOrEqual(groupSize);
    }

    private void checkUniqueness(Group group) {
        Group existingGroup = groupDao.getByName(group.getName());
        if (existingGroup != null && existingGroup.getId() != group.getId()) {
            log.debug(String.format("Groupwith name %s already exists.", group.getName()));
            throw new NotUniqueEntityException(String.format("Group with name %s already exists.", group.getName()));
        }
    }
}
