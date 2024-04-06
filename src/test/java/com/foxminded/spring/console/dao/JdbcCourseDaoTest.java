package com.foxminded.spring.console.dao;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;

import com.foxminded.school.model.Course;
import com.foxminded.spring.console.SpringJdbcConfiguration;
import com.foxminded.spring.console.dao.jdbc.JdbcCourseDao;

@Sql({ "/drop_schema.sql", "/schema.sql" })
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringJdbcConfiguration.class)
class JdbcCourseDaoTest {

    // static PostgreSQLContainer<?> postgres = new
    // PostgreSQLContainer<>("postgres:alpine3.19");

    @Autowired
    JdbcCourseDao courseDao;
    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {

    }

    @Test
    void getAll() {
        // given
        insertCourse();
        List<Course> expected = Arrays.asList(new Course(1, "C"));
        // when
        List<Course> actual = courseDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create() {
        // given
        Course course = new Course();
        course.setName("C");
        // when
        courseDao.create(course);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
    }

    @Test
    void update() {
        // given
        insertCourse();
        Course course = new Course(1, "B");
        // when
        courseDao.update(course);
        // then
        assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "courses", "course_name='B' and course_id=1"));
    }

    @Test
    void delete() {
        // given
        insertCourse();
        // when
        courseDao.delete(new Course(1, "C"));
        // then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
    }

    @Test
    void getStudentCourses() {
        // given
        insertCourse();
        insertStudent();
        insertStudentCourses();
        List<Course> expected = Arrays.asList(new Course(1, "C"));
        // when
        List<Course> actual = courseDao.getStudentCourses(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void addStudentCourses() {
        // given
        insertCourse();
        insertStudent();
        // when
        courseDao.addStudentCourses(1, 1);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses"));
    }

    @Test
    void removeStudentFromCourse() {
        // given
        insertCourse();
        insertStudent();
        insertStudentCourses();
        // when
        courseDao.removeStudentFromCourse(1, 1);
        // then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses"));
    }

    private void insertCourse() {
        jdbcTemplate.execute("INSERT INTO courses (course_name) VALUES ('C')");
    }

    private void insertStudent() {
        jdbcTemplate.execute("INSERT INTO students (first_name, last_name) VALUES ('S', 'S')");
    }

    private void insertStudentCourses() {
        jdbcTemplate.execute("INSERT INTO students_courses (course_id, student_id) VALUES (1, 1)");
    }
}
