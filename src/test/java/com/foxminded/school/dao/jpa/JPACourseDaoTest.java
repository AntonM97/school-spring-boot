package com.foxminded.school.dao.jpa;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.jpa.JPACourseDao;
import com.foxminded.school.model.Course;


@Sql(scripts = { "/drop_schema.sql", "/schema.sql",
        "/data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
        JPACourseDao.class}))
@AutoConfigureTestDatabase(replace = Replace.NONE)
class JPACourseDaoTest extends TestcontainerTest {
  //TODO change the source entity manager instead of jdbc dao
    
    @Autowired
    private CourseDao courseDao;

    @Test
    void getById() {
        // given
        Course expected = new Course(1, "C");
        // when
        Course actual = courseDao.getById(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getById_shouldReturnNull_whenCourseWasNotFound() {
        assertNull(courseDao.getById(500));
    }

    @Test
    void getAll() {
        // given
        List<Course> expected = Arrays.asList(new Course(1, "C"), new Course(2, "C2", "description"));
        // when
        List<Course> actual = courseDao.getAll();
        // then
        assertEquals(expected, actual);
    }
/*
    @Test
    void create_shouldAddCourseToDBAndAddId() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses");
        Course course = new Course();
        course.setName("C3");
        course.setDescription("description");
        // when
        courseDao.create(course);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
        assertEquals(3, course.getId());
    }

    @Test
    void create_shouldAddCoursesEvenWithoutDescription() {
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses");
        Course course = new Course();
        course.setName("C3");
        // when
        courseDao.create(course);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
        assertEquals(3, course.getId());
    }

    @Test
    void update() {
        // given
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
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses");
        // when
        courseDao.delete(new Course(1, "C"));
        // then
        assertEquals(rowCount - 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "courses"));
    }

    @Test
    void getByStudentId() {
        // given
        List<Course> expected = Arrays.asList(new Course(1, "C"));
        // when
        List<Course> actual = courseDao.getByStudentId(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getByStudentId_shouldReturnEmptyList_whenThereAreNoSuchStudentOrCourses() {
        // given
        List<Course> expected = new ArrayList<>();
        // when
        List<Course> actual = courseDao.getByStudentId(5678);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getByName_shouldReturnNull_whenCourseWithGivenNameDoesNotExist() {
        assertNull(courseDao.getByName("Non Existent Course Name"));
    }

    @Test
    void getByName_shouldReturnCourseWithGivenName_whenExists() {
        // given
        Course expected = new Course(1, "C");
        // when
        Course actual = courseDao.getByName("C");
        // then
        assertEquals(expected, actual);
    }*/
}
