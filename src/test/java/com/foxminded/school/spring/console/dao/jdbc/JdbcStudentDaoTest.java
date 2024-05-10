package com.foxminded.school.spring.console.dao.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.jdbc.JdbcTestUtils;

import com.foxminded.school.dao.jdbc.JdbcGroupDao;
import com.foxminded.school.dao.jdbc.JdbcStudentDao;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Sql(scripts = { "/drop_schema.sql", "/schema.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@JdbcTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { JdbcTemplate.class,
         JdbcStudentDao.class, JdbcGroupDao.class }))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JdbcStudentDaoTest extends TestcontainerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private JdbcStudentDao studentDao;

    @Test
    void getById() {
        // given
        insertGroup();
        insertStudent();
        Student expected = new Student(1, "A", "A", new Group(1, "testGroup"));
        // when
        Student actual = studentDao.getById(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getAll_shouldReturnListOfStudents() {
        // given
        insertStudent();
        insertGroup();
        List<Student> expected = Arrays.asList(new Student(1, "A", "A", new Group(1, "testGroup")));
        // when
        List<Student> actual = studentDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create_shouldAddNewStudent() {
        // given
        Student student = new Student(1, "A", "A", new Group(1, "testGroup"));
        // when
        studentDao.create(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void create_shouldAddNewStudentEvenIfGroupIsNull() {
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
        insertGroup();
        Student student = new Student();
        student.setFirstName("A");
        student.setLastName("B");
        student.setGroup(new Group(1, "testGroup"));
        // when
        studentDao.create(student);
        // then
        assertEquals(1, student.getId());
    }

    @Test
    void update_shouldChangeDataOfStudent() {
        // given
        insertStudent();
        Student student = new Student(1, "B", "B", new Group(1, "testGroup"));
        // when
        studentDao.update(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "students",
                "first_name='B' AND last_name='B' AND group_id=1"));
    }

    @Test
    void update_shouldChangeDataOfStudentEvenIfGroupIsNull() {
        // given
        insertStudent();
        Student student = new Student(1, "B", "B", new Group(1, "testGroup"));
        // when
        studentDao.update(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "students",
                "first_name='B' AND last_name='B' AND group_id=1"));
    }

    @Test
    void delete_shouldRemoveStudentById() {
        // given
        insertStudent();
        Student student = new Student(1, "A", "A", new Group(1, "testGroup"));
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

    private void insertGroup() {
        jdbcTemplate.execute("INSERT INTO groups (group_name) VALUES ('testGroup')");
    }

    void insertStudent() {
        jdbcTemplate.execute("INSERT INTO students (first_name, last_name, group_id) VALUES ('A', 'A', 1)");
    }
}