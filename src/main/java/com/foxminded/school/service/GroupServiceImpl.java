package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

@Service
public class GroupServiceImpl implements GroupService{

    private GroupDao groupDao;

    public GroupServiceImpl(GroupDao groupDao) {
        this.groupDao = groupDao;
    }

    @Override
    public List<Group> getAll(){
        return groupDao.getAll();
    }
    
    @Override
    public Group getById(int id) {
        return groupDao.getById(id);
    }
    
    @Override
    public void create(Group group) {
        if(groupDao.getByName(group.getName()) == null) {
            groupDao.create(group);
        }
    }
    
    @Override
    public void update(Group group) {
        groupDao.update(group);
    }
    
    @Override
    public void delete(Group group) {
        groupDao.delete(group);
    }
    
    @Override
    public List<Group> getGroupSmallerThan(int groupSize) {
        return groupDao.getGroupSmallerThanOrEqual(groupSize);
    }
    
    @Override
    public boolean tableIsEmpty() {
        return groupDao.countRowsInTable()<=0;
    }
}
