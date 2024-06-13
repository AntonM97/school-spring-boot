package com.foxminded.school.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

class GroupServiceTest {
    
    @MockBean
    GroupDao groupDao;
    @MockBean
    RandomGenerator randomGenerator;
    @MockBean
    GroupService groupService;

    @Test
    void test() {
        
        
        
        List<Group> mockGeneratedGroups = new ArrayList<>();
        mockGeneratedGroups.add(new Group(1, "GR-45"));
        mockGeneratedGroups.add(new Group(2, "CK-24"));
        when(randomGenerator.generateGroups(2)).thenReturn(mockGeneratedGroups);
        
        List<Group> groups = randomGenerator.generateGroups(2);
        
        verify(randomGenerator).generateGroups(2);
        
    }

}
