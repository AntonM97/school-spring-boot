package com.foxminded.school.service;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;

import com.foxminded.school.dao.GroupDao;

@SpringBootTest(classes = { GroupServiceImpl.class })
@ContextConfiguration(classes = ServiceTestConfiguration.class)
class GroupServiceImplTest {
    
    @MockBean
    private GroupDao groupDao;
    
    @Autowired
    private GroupService groupService;
    
    @BeforeEach
    private void setUp() {
        groupService = new GroupServiceImpl(groupDao);
    }

    @Test
    void getAll() {
        groupService.getAll();
        verify(groupService).getAll();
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
