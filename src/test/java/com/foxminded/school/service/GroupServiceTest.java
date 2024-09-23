package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

class GroupServiceTest {

    private GroupDao groupDao;
    private GroupService groupService;

    @BeforeEach
    private void setUp() {
        groupDao = mock(GroupDao.class);
        groupService = new GroupService(groupDao);
    }

    @Test
    void getAll() {
        List<Group> expected = new ArrayList<Group>();
        when(groupDao.getAll()).thenReturn(expected);

        List<Group> actual = groupService.getAll();

        verify(groupDao).getAll();
        assertEquals(expected, actual);
    }

    @Test
    void getById() {
        Group expected = getGroup();
        when(groupDao.getById(1)).thenReturn(expected);
        
        Group actual = groupService.getById(1);
        
        verify(groupDao).getById(1);
        assertEquals(expected, actual);
    }

    @Test
    void create() {
        Group initial = new Group("CS-34");
        Group expected = new Group(1, "CS-34");
        
        //when(groupDao.create(initial)).
        
        groupService.create(initial);
        
        assertEquals(expected, initial);
    }

    @Test
    void update() {
        Group group = getGroup();
        
        groupService.update(group);
        
        verify(groupDao).update(group);
    }

    @Test
    void delete() {
        Group group = getGroup();
        
        groupService.delete(group);
        
        verify(groupDao).delete(group);
    }

    @Test
    void gerGroupSmallerThan() {
        groupService.getGroupSmallerThan(20);
        verify(groupDao).getGroupSmallerThanOrEqual(20);
    }
    
    private Group getGroup() {
        return new Group(1, "CS-23");
    }
}
