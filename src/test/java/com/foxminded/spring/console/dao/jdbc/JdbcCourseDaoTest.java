package com.foxminded.spring.console.dao.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.foxminded.school.model.Course;
import com.foxminded.spring.console.SpringJdbcConfiguration;
import com.foxminded.spring.console.dao.jdbc.JdbcCourseDao;

@Sql({ "/drop_schema.sql", "/schema.sql" })
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ContextConfiguration(classes = SpringJdbcConfiguration.class)
class JdbcCourseDaoTest {

    private static PostgreSQLContainer<?> container = new PostgreSQLContainer<>("postgres:alpine3.19").withReuse(true);
    
    @DynamicPropertySource
    public static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }
    
    @Autowired
    JdbcCourseDao courseDao;
    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeAll
    public static void setUp() {
        container.start();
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
    void create_shouldAddCourseToDB() {
        // given
        Course course = new Course();
        course.setName("C");
        // when
        courseDao.create(course);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
    }
    
    @Test
    void create_shouldAddIdFromDbToCourse() {
        //given
        Course course = new Course();
        course.setName("C");
        //when
        courseDao.create(course);
        //then
        assertEquals(1, course.getId());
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
