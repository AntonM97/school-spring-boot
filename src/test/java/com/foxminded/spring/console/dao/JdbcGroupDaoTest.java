package com.foxminded.spring.console.dao;

import static org.junit.Assert.assertEquals;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.jdbc.JdbcTestUtils;

import com.foxminded.school.model.Group;
import com.foxminded.spring.console.SpringJdbcConfiguration;
import com.foxminded.spring.console.dao.jdbc.JdbcGroupDao;

@Sql({"/drop_schema.sql", "/schema.sql"})
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringJdbcConfiguration.class)
class JdbcGroupDaoTest{
 
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private JdbcGroupDao groupDao;

    @BeforeEach
    public void setUp() {
        
    }
    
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
        //given
        Group group = new Group("G");
        //when
        groupDao.create(group);
        //then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "groups"));
    }
    
    @Test
    void create_shouldAddIdFromDb(){
        //given
        Group group = new Group("G");
        //when
        groupDao.create(group);
        //then
        assertEquals(1, group.getId());
    }
    
    @Test
    void update() {
        //given
        insertGroup();
        Group group = new Group(1, "C");
        //when
        groupDao.update(group);
        //then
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

    void insertGroup() {
        jdbcTemplate.execute("INSERT INTO groups (group_name) VALUES ('G')");
    }
    
}