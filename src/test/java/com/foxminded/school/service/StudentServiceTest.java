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
import com.foxminded.school.model.Course;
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
        List<Student> expected = new ArrayList<>();
        expected.add(new Student());
        when(studentDao.getAll()).thenReturn(expected);

        List<Student> actual = studentService.getAll();

        assertEquals(expected, actual);
    }

    @Test
    void create() {
        Student student = new Student("A", "B");

        studentService.create(student);

        verify(studentDao).create(student);
    }

    void create_shouldNotAddTheStudent_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student("A", "B");
        student.getCourses().addAll(Arrays.asList(new Course("test course1"), new Course("test course2"),
                new Course("test course3"), new Course("test course4")));

        studentService.create(student);

        verify(studentDao).getByName("A", "B");
        verifyNoMoreInteractions(studentDao);
    }

    void create_shouldAddTheStudentAndItsCourses_whenCoursesAreLessThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3")));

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
    void update_shouldUpdateRelatedCourses_whenAddsCourses() {
        // given
        Student student = new Student(1, "A", "A");
        Course course = new Course(1, "C");
        student.getCourses().add(course);
        List<Course> emptyList = new ArrayList<Course>();
        when(courseDao.getByStudentId(1)).thenReturn(emptyList);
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
}
