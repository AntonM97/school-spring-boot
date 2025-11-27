package com.foxminded.school.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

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

import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.dao.jpa.JPAGroupDao;
import com.foxminded.school.dao.jpa.JPAStudentDao;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@SqlMergeMode(MergeMode.MERGE)
@Sql(scripts = { "/drop_schema.sql", "/schema.sql",
        "/data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
        JPAStudentDao.class, JPAGroupDao.class }))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JPAStudentDaoTest extends TestcontainerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;//TODO change the source
    @Autowired
    private StudentDao studentDao;

    @Test
    void getAll_shouldReturnListOfStudents() {
        // given
        List<Student> expected = Arrays.asList(new Student(1, "A", "A", new Group(1, "G")), new Student(2, "S", "S"));
        // when
        List<Student> actual = studentDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getById() {
        // given
        Student expected = new Student(1, "A", "A", new Group(1, "G"));
        // when
        Student actual = studentDao.getById(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getByCourseId_shouldReturnListOfStudents_whenCoursesAreAssigned() {
        // given
        List<Student> expected = Arrays.asList(new Student(1, "A", "A"));
        // when
        List<Student> actual = studentDao.getByCourseId(1);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create_shouldCreateStudentAndGenerateId() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students");
        Student student = new Student(3, "C", "C", new Group(1, "G"));
        // when
        studentDao.create(student);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
        assertEquals(3, student.getId());
    }

    @Test
    void create_shouldAddNewStudentEvenIfGroupIsNull() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students");
        Student student = new Student();
        student.setFirstName("A");
        student.setLastName("A");
        // when
        studentDao.create(student);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void update_shouldChangeDataOfStudent() {
        // given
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
        Student student = new Student(1, "B", "B");
        // when
        studentDao.update(student);
        // then
        assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "students",
                "first_name='B' AND last_name='B' AND group_id IS NULL"));
    }

    @Test
    void delete_shouldRemoveStudentById() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students");
        Student student = new Student(1, "A", "A", new Group(1, "testGroup"));
        // when
        studentDao.delete(student);
        // then
        assertEquals(rowCount - 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void deleteById() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students");
        // when
        studentDao.deleteById(1);
        // then
        assertEquals(rowCount - 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students"));
    }

    @Test
    void addStudentCourses() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses");
        // when
        studentDao.addStudentCourses(2, 1);
        // then
        assertEquals(rowCount + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses"));
    }

    @Test
    void removeStudentFromCourse() {
        // given
        int rowCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses");
        // when
        studentDao.removeStudentFromCourse(1, 1);
        // then
        assertEquals(rowCount - 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "students_courses"));
    }
    
    @Test
    void getByGroupId() {
        //given
        List<Student> expected = Arrays.asList(new Student(1, "A", "A"));
        //when
        List<Student> actual = studentDao.getByGroupId(1);
        //then
        assertEquals(expected, actual);
    }    
}