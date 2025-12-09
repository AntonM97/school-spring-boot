package com.foxminded.school.dao.jpa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.context.jdbc.SqlMergeMode.MergeMode;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SqlMergeMode(MergeMode.MERGE)
@Sql(scripts = { "/drop_schema.sql", "/schema.sql",
        "/data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { JPAGroupDao.class }))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JPAGroupDaoTest extends TestcontainerTest {

    @PersistenceContext
    private EntityManager em;
    @Autowired
    private GroupDao groupDao;

    @Test
    void getById_shouldReturnGroupObjectByItsId_whenExists() {
        // given
        Group expected = new Group(1, "G");
        // when
        Group actual = groupDao.getById(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getAll_shouldReturnListOfAllGroups() {
        // given
        List<Group> expected = Arrays.asList(new Group(1, "G"));
        // when
        List<Group> actual = groupDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create_shouldAddGroupIntoDB() {
        // given
        Group group = new Group("G2");
        // when
        groupDao.create(group);
        // then
        assertNotNull(group.getId());
        assertNotNull(em.find(Group.class, group.getId()));
    }

    @Test
    void update_chouldChangeGroupData_whenGroupWithExistentIdHasChangedSomeData() {
        // given
        Group group = new Group(1, "C");
        // when
        groupDao.update(group);
        // then
        assertEquals(group, em.find(Group.class, group.getId()));
    }

    @Test
    void delete_shouldRemoveGroupFromDB() {
        // given
        Group group = new Group(0, "G");
        em.persist(group);
        em.flush();
        // when
        groupDao.delete(group);
        // then
        assertNull(em.find(Group.class, group.getId()));
    }

    @Test
    void getGroupSmallerThanOrEqual_shouldFindGroupWithNumberOfStudentsSmallerOrEqualThen_whenPassedParameter() {
        // given
        List<Group> expected = Arrays.asList(new Group(1, "G"));
        // when
        List<Group> actual = groupDao.getGroupSmallerThanOrEqual(10);
        // than
        assertEquals(expected, actual);
    }
}