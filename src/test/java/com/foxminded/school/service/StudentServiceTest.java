package com.foxminded.school.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.exceptions.StudentAlreadyExistsException;
import com.foxminded.school.exceptions.TooMuchCoursesException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentDao studentDao;
    @Mock
    private CourseDao courseDao;

    @InjectMocks
    StudentService studentService;

    @Test
    void getAll() {
        // given
        List<Student> expected = Arrays.asList(new Student());
        when(studentDao.getAll()).thenReturn(expected);
        // when
        List<Student> actual = studentService.getAll();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void create() {
        // given
        Student student = new Student("A", "D");
        Group group = new Group(1, "MO-25");
        student.setGroup(group);
        group.getStudents().add(student);
        when(studentDao.getByName("A", "D")).thenReturn(new Student());
        when(studentDao.getByGroupId(1)).thenReturn(Arrays.asList(new Student(1, "B", "C")));
        setField(studentService, "maxGroupSize", 3);
        // when
        studentService.create(student);
        // then
        verify(studentDao).create(student);
    }

    @Test
    void create_shouldThrowGroupIsFullException_whenGroupHasMoreStudentsThanMaxAllowed() {
        int maxGroupSize = 3;
        Group group = new Group(1, "MO-25");
        List<Student> mockStudentsFromDB = new ArrayList<>();
        for (int i = 1; i <= maxGroupSize; i++) {
            mockStudentsFromDB.add(new Student(i, String.valueOf(i), String.valueOf(i)));
        }
        when(studentDao.getByName("A", "B")).thenReturn(new Student());
        group.setStudents(mockStudentsFromDB);
        when(studentDao.getByGroupId(group.getId())).thenReturn(mockStudentsFromDB);
        setField(studentService, "maxGroupSize", maxGroupSize);

        Student student = new Student("A", "B");
        group.getStudents().add(student);
        student.setGroup(group);

        assertThrows(GroupIsFullException.class, () -> studentService.create(student));
    }

    @Test
    void create_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student("A", "B");
        when(studentDao.getByName("A", "B")).thenReturn(new Student());
        student.getCourses().addAll(Arrays.asList(new Course("test course1"), new Course("test course2"),
                new Course("test course3"), new Course("test course4")));

        assertThrows(TooMuchCoursesException.class, () -> studentService.create(student));
    }

    @Test
    void create_shouldThrowStudentAlreadyExistsException_whenStudentWithSuchNameAreadyExists() {
        // given
        Student student = new Student(1, "testName", "testSurname");
        // given
        when(studentDao.getByName("testName", "testSurname")).thenReturn(new Student(2, "testName", "testSurname"));
        // then
        Exception thrown = assertThrows(StudentAlreadyExistsException.class, () -> studentService.create(student));
        assertTrue(thrown.getMessage().contains("Student with name testName testSurname already exists in database."));
    }

    @Test
    void create_shouldAddTheStudentAndItsCourses_whenCoursesAreLessThanOrEqualMaxAllowed() {
        Student student = new Student(1, "A", "B");
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3")));
        setField(studentService, "maxCoursePerStudent", 3);
        when(studentDao.getByName("A", "B")).thenReturn(new Student());

        studentService.create(student);

        verify(studentDao).getByName("A", "B");
        verify(studentDao).create(student);
        verify(studentDao).addStudentCourses(1, 1);
        verify(studentDao).addStudentCourses(1, 2);
        verify(studentDao).addStudentCourses(1, 3);
    }

    @Test
    void deleteStudentById() {
        studentService.deleteStudentById(1);

        verify(studentDao).deleteById(1);
    }

    @Test
    void checkIfExistById() {
        studentService.checkIfExistById(1);

        verify(studentDao).getById(1);
    }

    @Test
    void getStudentByCourse() {
        // given
        Course course = new Course(1, "Test Course");
        List<Student> students = new ArrayList<>();
        when(studentDao.getByCourseId(1)).thenReturn(students);
        // when
        studentService.getStudentsByCourse(course);
        // then
        verify(studentDao).getByCourseId(1);
    }

    @Test
    void getById() {
        // given
        Student expected = new Student(1, "Test", "Student");
        when(studentDao.getById(1)).thenReturn(expected);
        // when
        Student actual = studentService.getById(1);
        // then
        verify(studentDao).getById(1);
        assertEquals(expected, actual);
    }

    @Test
    void update() {
        // given
        Student student = new Student(1, "A", "B");
        when(studentDao.getByName("A", "B")).thenReturn(new Student());
        // when
        studentService.update(student);
        // then
        verify(studentDao).update(student);
    }

    @Test
    void update_shouldUpdateRelatedCourses_whenAddsCourses() {
        // given
        Student student = new Student(1, "A", "A");
        Course course = new Course(1, "C");
        student.getCourses().add(course);
        when(studentDao.getByName("A", "A")).thenReturn(student);
        when(courseDao.getByStudentId(1)).thenReturn(new ArrayList<>());
        setField(studentService, "maxCoursePerStudent", 3);
        // when
        studentService.update(student);
        // then
        verify(studentDao).update(student);
        verify(studentDao).addStudentCourses(student.getId(), course.getId());
    }

    @Test
    void update_shouldUpdateRelatedCourses_whenRemovesCourses() {
        // given
        Student student = new Student(1, "A", "A");
        when(courseDao.getByStudentId(1)).thenReturn(Arrays.asList(new Course(1, "C")));
        when(studentDao.getByName("A", "A")).thenReturn(student);
        // when
        studentService.update(student);
        // then
        verify(studentDao).removeStudentFromCourse(1, 1);
    }

    @Test
    void update_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        when(studentDao.getByName("A", "B")).thenReturn(student);
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3"), new Course(4, "test course4")));

        assertThrows(TooMuchCoursesException.class, () -> studentService.update(student));
    }

    @Test
    void update_shouldThrowGroupIsFullException_whenStudentsInGroupAreMoreThanMaxAllowed() {
        int maxGroupSize = 3;
        Student student = new Student(1, "A", "B");
        Group group = new Group(1, "testGroup");
        for (int i = 1; i <= 3; i++) {
            group.getStudents().add(new Student(i, String.valueOf(i), String.valueOf(i)));
        }
        group.getStudents().add(student);
        student.setGroup(group);
        when(studentDao.getByName("A", "B")).thenReturn(student);
        setField(studentService, "maxGroupSize", maxGroupSize);

        assertThrows(GroupIsFullException.class, () -> studentService.update(student));
    }

    @Test
    void update_shouldThrowStudentAlreadyExistsException_whenRenameToOneAlreadyExistingInDB() {
        Student student = new Student(1, "testName", "testSurname");

        when(studentDao.getByName("testName", "testSurname")).thenReturn(student);
        studentService.update(student);
        verify(studentDao).update(student);

        when(studentDao.getByName(student.getFirstName(), student.getLastName())).thenReturn(new Student(2, "A", "B"));
        Exception thrown = assertThrows(StudentAlreadyExistsException.class, () -> studentService.update(student));
        assertTrue(thrown.getMessage().contains("Student with name testName testSurname already exists in database."));
    }
}
