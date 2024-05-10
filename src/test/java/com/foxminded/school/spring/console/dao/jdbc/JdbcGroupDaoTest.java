package com.foxminded.school.spring.console.dao.jdbc;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.jdbc.JdbcTestUtils;

import com.foxminded.school.dao.jdbc.JdbcGroupDao;
import com.foxminded.school.model.Group;

@Sql(scripts = { "/drop_schema.sql", "/schema.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@JdbcTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
                 JdbcGroupDao.class, JdbcTemplate.class
        })
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JdbcGroupDaoTest extends TestcontainerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private JdbcGroupDao groupDao;

    @Test
    void getAll_shouldReturnListOfAllGroups() {
        // given
        insertGroup();
        List<Group> groupsExpected = Arrays.asList(new Group(1, "G"));
        // when
        List<Group> groupsActual = groupDao.getAll();
        // then
        assertEquals(groupsExpected, groupsActual);
    }

    @Test
    void create() {
        // given
        Group group = new Group("G");
        // when
        groupDao.create(group);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups"));
    }

    @Test
    void create_shouldAddIdFromDb() {
        // given
        Group group = new Group("G");
        // when
        groupDao.create(group);
        // then
        assertEquals(1, group.getId());
    }

    @Test
    void update() {
        // given
        insertGroup();
        Group group = new Group(1, "C");
        // when
        groupDao.update(group);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "groups", "group_id=1 AND group_name='C'"));
    }

    @Test
    void delete_shouldRemoveGroupById() {
        // given
        insertGroup();
        Group group = new Group(1, "G");
        // when
        groupDao.delete(group);
        // then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups"));
    }

    @Test
    void getGroupSmallerThanOrEqual() {
        // given
        insertGroup();
        insertStudent();
        List<Group> expected = Arrays.asList(new Group(1, "G"));
        // when
        List<Group> actual = groupDao.getGroupSmallerThanOrEqual(10);
        // than
        assertEquals(expected, actual);
    }

    private void insertGroup() {
        jdbcTemplate.execute("INSERT INTO groups (group_name) VALUES ('G')");
    }

    private void insertStudent() {
        jdbcTemplate.execute("INSERT INTO students (first_name, last_name, group_id) VALUES ('A', 'A', 1)");
    }

}