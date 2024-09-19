package com.foxminded.school.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;

import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

@SpringBootTest(classes = { StudentServiceImpl.class })
@ContextConfiguration(classes = ServiceTestConfiguration.class)
class StudentServiceImplTest {

    @MockBean
    private StudentDao studentDao;
    
    @Autowired
    private StudentService studentService;

    @Test
    void addStudent() {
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
    void addStudentCourses() {
        when(studentDao.addStudentCourses(1, 1)).thenReturn(1);

        boolean isAdded = studentService.addStudentCourses(1, 1);
        verify(studentDao).addStudentCourses(1, 1);
        assertTrue(isAdded);
    }

    @Test
    void removeStudentFromCourse() {
        studentService.removeStudentFromCourse(1, 1);
        verify(studentDao).removeStudentFromCourse(1, 1);
    }

    @Test
    void tableIsEmpty() {
        studentService.tableIsEmpty();
        verify(studentDao).countRowsInTable();
    }
}
