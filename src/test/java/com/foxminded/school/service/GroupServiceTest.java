package com.foxminded.school.service;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foxminded.school.dao.GroupDao;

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
        groupService.getAll();
        verify(groupDao).getAll();
    }
    
    @Test
    void getById() {
        groupService.getById(1);
        verify(groupDao).getById(1);
    }
    
    @Test
    void gerGroupSmallerThan() {
        groupService.getGroupSmallerThan(20);
        verify(groupDao).getGroupSmallerThanOrEqual(20);
    }
    
    @Test
    void tableIsEmpty() {
        groupService.tableIsEmpty();
        verify(groupDao).countRowsInTable();
    }
}
