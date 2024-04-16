package com.foxminded.school.spring.console.dao.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.jdbc.JdbcTestUtils;

import com.foxminded.school.SpringJdbcConfiguration;
import com.foxminded.school.dao.jdbc.JdbcStudentDao;
import com.foxminded.school.model.Student;

@Sql({ "/drop_schema.sql", "/schema.sql" })
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringJdbcConfiguration.class)
class JdbcStudentDaoTest extends TestcontainerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    private JdbcStudentDao studentDao;

    @BeforeEach
    void initialize() {
        studentDao = new JdbcStudentDao(jdbcTemplate);
    }

    @Test
    void getAll_shouldReturnListOfStudents() {
        // given
        insertStudent();
        List<Student> expected = Arrays.asList(new Student(1, "A", "A", 1));
        // when
        List<Student> actual = studentDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create_shouldAddNewStudent() {
        // given
        Student student = new Student(1, "A", "A");
        // when
        studentDao.create(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void create_shouldAddIdToStudent() {
        // given
        Student student = new Student();
        student.setFirstName("A");
        student.setLastName("B");
        // when
        studentDao.create(student);
        // then
        assertEquals(1, student.getId());
    }

    @Test
    void update_shouldChangeDataOfStudent() {
        // given
        insertStudent();
        Student student = new Student(1, "B", "B", 2);
        // when
        studentDao.update(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "students",
                "first_name='B' AND last_name='B' AND group_id=2"));
    }

    @Test
    void delete_shouldRemoveStudentById() {
        // given
        insertStudent();
        Student student = new Student(1, "A", "A", 1);
        // when
        studentDao.delete(student);
        // then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void addStudentCourses() {
        // given
        insertCourse();
        insertStudent();
        // when
        studentDao.addStudentCourses(1, 1);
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
        studentDao.removeStudentFromCourse(1, 1);
        // then
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses"));
    }

    private void insertCourse() {
        jdbcTemplate.execute("INSERT INTO courses (course_name) VALUES ('C')");
    }

    private void insertStudentCourses() {
        jdbcTemplate.execute("INSERT INTO students_courses (course_id, student_id) VALUES (1, 1)");
    }

    void insertStudent() {
        jdbcTemplate.execute("INSERT INTO students (first_name, last_name, group_id) VALUES ('A', 'A', 1)");
    }
}