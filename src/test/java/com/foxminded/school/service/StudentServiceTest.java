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
    void addStudent_shouldAddStudent() {
        Student student = new Student("A", "B");

        studentService.addStudent("A", "B");

        verify(studentDao).create(student);
    }
    
    @Test
    void addStudent_shouldAddStudent_whenGivenNameAndSurname() {
        Student student = new Student("A", "B");
        
        studentService.addStudent("A", "B");

        verify(studentDao).create(student);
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
        //given
        Student student = new Student(1, "A", "A");
        student.getCourses().add(new Course(1, "C"));
        when(courseDao.getByStudentId(1)).thenReturn(new ArrayList<>());
        
        //when
        studentService.update(student);
        
        //then
        verify(courseDao).getByStudentId(1);
        verify(studentDao).addStudentCourses(1, 1);
    }
    
    @Test
    void update_shouldUpdateRelatedCourses_whenRemovesCourses() {
        //given
        Student student = new Student(1, "A", "A");
        when(courseDao.getByStudentId(1)).thenReturn(Arrays.asList(new Course(1, "C")));
        
        //when
        studentService.update(student);
        
        //then
        verify(courseDao).getByStudentId(1);
        verify(studentDao).removeStudentFromCourse(1, 1);
    }
}
