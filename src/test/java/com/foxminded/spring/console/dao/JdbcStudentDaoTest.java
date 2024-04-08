package com.foxminded.spring.console.dao;

import static org.junit.Assert.assertEquals;

import java.io.FileInputStream;
import java.io.IOException;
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

import com.foxminded.school.model.Student;
import com.foxminded.spring.console.SpringJdbcConfiguration;
import com.foxminded.spring.console.dao.jdbc.JdbcStudentDao;

@Sql({"/drop_schema.sql", "/schema.sql"})
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringJdbcConfiguration.class)
class JdbcStudentDaoTest{

    @Autowired
    private JdbcStudentDao studentDao;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        //TODO @Sql({"/drop_schema.sql", "/schema.sql"})
    }
    
    @Test
    void getAll_shouldReturnListOfStudents() {
        //given
        insertStudent();
        List<Student> expected = Arrays.asList(new Student(1, "A", "A", 1));
        //when
        List<Student> actual = studentDao.getAll();
        //then
        assertEquals(expected, actual);
    }
    
    @Test
    void create_shouldAddNewStudent() {
        //given
        Student student = new Student(1, "A", "A", 1);
        //when
        studentDao.create(student);
        //then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }
    
    @Test
    void create_shouldAddIdToStudent() {
        //given
        Student student = new Student();
        student.setFirstName("A");
        student.setLastName("B");
        student.setGroupId(1);
        //when
        studentDao.create(student);
        //then
        assertEquals(1, student.getId());
    }
    
    @Test
    void update_shouldChangeDataOfStudent() {
        //given
        insertStudent();
        Student student = new Student(1, "B", "B", 2);
        //when
        studentDao.update(student);
        //then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "students", "first_name='B' AND last_name='B' AND group_id=2"));
    }
    
    @Test
    void delete_shouldRemoveStudentById() {
        //given
        insertStudent();
        Student student = new Student(1, "A", "A", 1);
        //when
        studentDao.delete(student);
        //then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }
    
    void insertStudent() {
        jdbcTemplate.execute("INSERT INTO students (first_name, last_name, group_id) VALUES ('A', 'A', 1)");
    }
}