package com.foxminded.school.dao.jpa;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.jdbc.Sql;

import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

//@SqlMergeMode(MergeMode.MERGE)
@Sql(scripts = { "/drop_schema.sql", "/schema.sql",
        "/data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { JPAStudentDao.class,
        JPAGroupDao.class }))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JPAStudentDaoTest extends TestcontainerTest {

    @PersistenceContext
    private EntityManager em;
    @Autowired
    private StudentDao studentDao;

    @Test
    void getAll_shouldReturnListOfAllStudents() {
        // given
        Student s1 = new Student(1, "A", "A", new Group(1, "G"));
        s1.getCourses().add(em.find(Course.class, 1));
        List<Student> expected = Arrays.asList(s1, new Student(2, "S", "S"));
        // when
        List<Student> actual = studentDao.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void getById_shouldReturnStudentObject_whenParameterPassed() {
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
        Student student = new Student("C", "C");
        student.setGroup(new Group(1, "G"));
        // when
        studentDao.create(student);
        // then
        assertNotNull(student.getId());
        assertNotNull(em.find(Student.class, student.getId()));
    }

    @Test
    void create_shouldAddNewStudentEvenIfGroupIsNull() {
        // given
        Student student = new Student("TestFirstName", "TestLastName");
        // when
        studentDao.create(student);
        // then
        assertNotNull(em.find(Student.class, student.getId()));
    }

    @Test
    void update_shouldChangeDataOfStudent_whenStudentObjectWithSameIdButDifferentStateIsPassed() {
        // given
        Student student = new Student(1, "B", "B", new Group(1, "testGroup"));
        // when
        studentDao.update(student);
        // then
        assertEquals(em.find(Student.class, student.getId()), student);
    }

    @Test
    void update_shouldChangeDataOfStudentEvenIfGroupIsNull() {
        // given
        Student student = new Student("TestName", "TestSurname");
        em.persist(student);
        em.flush();
        Student updatedStudent = new Student(student.getId(), "UpdatedName", "UpdatedSurname");
        // when
        studentDao.update(updatedStudent);
        // then
        assertEquals(em.find(Student.class, student.getId()), updatedStudent);
    }

    @Test
    void delete_shouldRemoveStudentFromDB_whenStudentObjectExistentInDbIsPassed() {
        // given
        Student persistedStudent = em.find(Student.class, 1);
        // when
        studentDao.delete(persistedStudent);
        // then
        assertNull(em.find(Student.class, persistedStudent.getId()));
    }

    @Test
    void deleteById_shouldRemoveStudentFromDB_whenParameterPassed() {
        //given
        assertNotNull(em.find(Student.class, 1));
        // when
        studentDao.deleteById(1);
        // then
        assertNull(em.find(Student.class, 1));
    }

    @Test
    void addStudentCourses_shouldAddCourseToTheStudent_whenIdsOfStudentAndCourseArePassed() {
        int studentId = 2;
        int courseId = 1;
        // when
        studentDao.addStudentCourses(studentId, courseId);
        // then
        assertEquals(em.find(Student.class, 2).getCourses().get(0), new Course(1, "C"));
    }

    @Test
    void removeStudentFromCourse_shouldRemoveCourseFromStudent_whenPassedIdsOfConnectedStudentAndCourse() {
        // given
        int studentId = 1;
        int courseId = 1;
        // when
        studentDao.removeStudentFromCourse(studentId, courseId);
        // then
        assertTrue(em.find(Student.class, studentId).getCourses().isEmpty());
    }

    @Test
    void getByGroupId_shouldReturnListOfStudentsMakingPartOfTheGroup_whenGroupIdIsPassed() {
        // given
        List<Student> expected = Arrays.asList(new Student(1, "A", "A"));
        // when
        List<Student> actual = studentDao.getByGroupId(1);
        // then
        assertEquals(expected, actual);
    }
}