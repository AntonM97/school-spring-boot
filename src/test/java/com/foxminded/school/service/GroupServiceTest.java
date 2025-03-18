package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Group;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock
    private GroupDao groupDao;

    @InjectMocks
    private GroupService groupService;

    @Test
    void getAll() {
        List<Group> expected = new ArrayList<>();
        expected.add(getGroup());
        when(groupDao.getAll()).thenReturn(expected);

        List<Group> actual = groupService.getAll();

        assertEquals(expected, actual);
    }

    @Test
    void getById() {
        Group expected = getGroup();
        when(groupDao.getById(1)).thenReturn(expected);

        Group actual = groupService.getById(1);

        assertEquals(expected, actual);
    }

    @Test
    void create() {
        Group group = new Group("CS-34");

        when(groupDao.getByName("CS-34")).thenReturn(new Group());
        groupService.create(group);

        verify(groupDao).create(group);
    }

    @Test
    void create_shouldThrowNotUniqueEntityException_whenGroupWithGivenNameAlreadyExists() {
        Group newGroup = new Group("testGroup");
        Group existingGroup = new Group(2, "testGroup");

        when(groupDao.getByName("testGroup")).thenReturn(existingGroup);
        
        Exception thrown = assertThrows(NotUniqueEntityException.class, () -> groupService.create(newGroup));
        assertTrue(thrown.getMessage().contains("Group with name testGroup already exists."));
        verify(groupDao, never()).create(any(Group.class));
    }

    @Test
    void update_shouldUpdateGroup_whenGroupIdIsTheSame() {
        Group group = new Group(1, "CS-23");

        when(groupDao.getByName("CS-23")).thenReturn(group);
        groupService.update(group);

        verify(groupDao).update(group);
    }

    @Test
    void update_shouldThrowNotUniqueEntityException_whenGroupWithGivenNameAlreadyExists() {
        Group groupUpdate = new Group(1, "testGroup");
        Group existingGroup = new Group(2, "testGroup");

        when(groupDao.getByName("testGroup")).thenReturn(existingGroup);

        Exception thrown = assertThrows(NotUniqueEntityException.class, () -> groupService.update(groupUpdate));
        assertTrue(thrown.getMessage().contains("Group with name testGroup already exists."));
        verify(groupDao, never()).update(any(Group.class));
    }

    @Test
    void delete() {
        Group group = getGroup();

        groupService.delete(group);

        verify(groupDao).delete(group);
    }

    @Test
    void gerGroupsSmallerThan() {
        int maxSize = 20;
        List<Group> expected = new ArrayList<>();
        for (int i = 1; i <= maxSize; i++) {
            expected.add(new Group(i, String.valueOf(i)));
        }
        when(groupDao.getGroupSmallerThanOrEqual(maxSize)).thenReturn(expected);

        List<Group> actual = groupService.getGroupsSmallerThan(20);

        assertEquals(expected, actual);
    }

    private Group getGroup() {
        return new Group(1, "CS-23");
    }
}
