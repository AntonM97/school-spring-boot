package com.foxminded.school.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    private int maxCoursePerStudent = 3;
    private int maxGroupSize = 30;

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
        Student student = new Student("A", "B");
        Group group = new Group(1, "MO-25");
        student.setGroup(group);
        group.getStudents().add(student);
        student.setGroup(group);
        when(studentDao.getByGroupId(group.getId())).thenReturn(Arrays.asList(new Student(1, "B", "C")));
        studentService.setMaxGroupSize(maxGroupSize);
        studentService.setMaxCoursesPerStudent(maxCoursePerStudent);
        // when
        studentService.create(student);
        // then
        verify(studentDao).create(student);
    }

    @Test
    void create_shouldThrowGroupIsFullException_whenGroupHasMoreStudentsThanMaxAllowed() {
        Group group = new Group(1, "MO-25");
        List<Student> mockStudentsFromDB = new ArrayList<>();
        for (int i = 1; i <= maxGroupSize; i++) {
            mockStudentsFromDB.add(new Student(i, String.valueOf(i), String.valueOf(i)));
        }
        group.setStudents(mockStudentsFromDB);
        studentService.setMaxGroupSize(maxGroupSize);
        when(studentDao.getByGroupId(group.getId())).thenReturn(mockStudentsFromDB);

        Student student = new Student("A", "B");
        group.getStudents().add(student);
        student.setGroup(group);

        assertThrows(GroupIsFullException.class, () -> studentService.create(student));
    }

    @Test
    void create_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student("A", "B");
        student.getCourses().addAll(Arrays.asList(new Course("test course1"), new Course("test course2"),
                new Course("test course3"), new Course("test course4")));

        assertThrows(TooMuchCoursesException.class, () -> studentService.create(student));
    }

    @Test
    void create_shouldThrowStudentAlreadyExistsException_whenStudentWithSuchNameAreadyExists() {
        // given
        Student student = new Student(1, "A", "B");
        // given
        when(studentDao.getByName("A", "B")).thenReturn(new Student(2, "A", "B"));
        // then
        assertThrows(StudentAlreadyExistsException.class, () -> studentService.create(student));
    }

    @Test
    void create_shouldAddTheStudentAndItsCourses_whenCoursesAreLessThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3")));
        studentService.setMaxCoursesPerStudent(maxCoursePerStudent);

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
        when(courseDao.getByStudentId(1)).thenReturn(new ArrayList<Course>());
        studentService.setMaxCoursesPerStudent(maxCoursePerStudent);
        // when
        studentService.update(student);
        // then
        verify(studentDao).update(student);
        verify(courseDao).getByStudentId(1);
        verify(studentDao).addStudentCourses(student.getId(), course.getId());
    }

    @Test
    void update_shouldUpdateRelatedCourses_whenRemovesCourses() {
        // given
        Student student = new Student(1, "A", "A");
        when(courseDao.getByStudentId(1)).thenReturn(Arrays.asList(new Course(1, "C")));
        // when
        studentService.update(student);
        // then
        verify(courseDao).getByStudentId(1);
        verify(studentDao).removeStudentFromCourse(1, 1);
    }

    @Test
    void update_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3"), new Course(4, "test course4")));

        assertThrows(TooMuchCoursesException.class, () -> studentService.update(student));
    }

    @Test
    void update_shouldThrowGroupIsFullException_whenStudentsInGroupAreMoreThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        Group group = new Group(1, "testGroup");
        for (int i = 1; i == maxGroupSize; i++) {
            group.getStudents().add(new Student(i, String.valueOf(i), String.valueOf(i)));
        }
        group.getStudents().add(student);
        student.setGroup(group);

        assertThrows(GroupIsFullException.class, () -> studentService.update(student));
    }

    @Test
    void update_shouldThrowStudentAlreadyExistsException_whenRenameToOneAlreadyExistingInDB() {
        Student student = new Student(1, "A", "B");

        when(studentDao.getByName("A", "B")).thenReturn(student);
        studentService.update(student);
        verify(studentDao).update(student);

        when(studentDao.getByName(student.getFirstName(), student.getLastName())).thenReturn(new Student(2, "A", "B"));
        assertThrows(StudentAlreadyExistsException.class, () -> studentService.update(student));
    }
}
