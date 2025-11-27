package com.foxminded.school.dao.jpa;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.context.jdbc.SqlMergeMode.MergeMode;
import org.springframework.test.jdbc.JdbcTestUtils;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;

@SqlMergeMode(MergeMode.MERGE)
@Sql(scripts = { "/drop_schema.sql", "/schema.sql",
        "/data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
        JPAGroupDao.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JPAGroupDaoTest extends TestcontainerTest {
    
    @PersistenceContext
    private EntityManager em;
    @Autowired
    private GroupDao groupDao;    
    
    @Test
    void getById() {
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
    void create() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups");
        Group group = new Group("G");
        // when
        groupDao.create(group);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups"));
        assertEquals(2, group.getId());
    }

    @Test
    void update() {
        // given
        Group group = new Group(1, "C");
        // when
        groupDao.update(group);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "groups", "group_id=1 AND group_name='C'"));
    }

    @Test
    void delete_shouldRemoveGroupById() {
        // given
        int initialRowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups");
        Group group = new Group(1, "G");
        // when
        groupDao.delete(group);
        // then
        assertEquals(initialRowCount - 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups"));
    }

    @Test
    void getGroupSmallerThanOrEqual() {
        // given
        List<Group> expected = Arrays.asList(new Group(1, "G"));
        // when
        List<Group> actual = groupDao.getGroupSmallerThanOrEqual(10);
        // than
        assertEquals(expected, actual);
    }
}