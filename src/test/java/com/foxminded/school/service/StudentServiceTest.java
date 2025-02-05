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
import org.springframework.beans.factory.annotation.Value;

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
    
    @Value("${generator.max-courses-per-student}")
    private int maxCoursePerStudent;
    @Value("${generator.max-group-size}")
    private int maxGroupSize;

    @Test
    void getAll() {
        List<Student> expected = new ArrayList<>();
        expected.add(new Student());
        when(studentDao.getAll()).thenReturn(expected);

        List<Student> actual = studentService.getAll();

        assertEquals(expected, actual);
    }

    @Test
    void create() {//TODO
        Student student = new Student("A", "B");
        student.setGroup(new Group(1, "MO-25"));
        
        studentService.create(student);

        verify(studentDao).create(student);
    }
    
    @Test
    void create_shouldThrowGroupIsFullException_whenGroupIsBiggerThanMaxAllowed() {
        Student student = new Student("A", "B");
        
    }

    @Test
    void create_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {//TODO
        Student student = new Student("A", "B");
        student.getCourses().addAll(Arrays.asList(new Course("test course1"), new Course("test course2"),
                new Course("test course3"), new Course("test course4")));

        verify(studentDao).getByName("A", "B");
        assertThrows(TooMuchCoursesException.class, ()->studentService.create(student));
    }
    
    @Test
    void create_shouldThrowStudentAlreadyExistsException_whenStudentWithSuchNameAreadyExists() {
        
    }

    @Test
    void create_shouldAddTheStudentAndItsCourses_whenCoursesAreLessThanMaxAllowed() {//TODO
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
    void update() {
        
    }

    @Test
    void update_shouldUpdateRelatedCourses_whenAddsCourses() {//TODO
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
    void update_shouldThrowTooMuchCoursesException_whenCoursesAreMoreThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        student.getCourses().addAll(Arrays.asList(new Course(1, "test course1"), new Course(2, "test course2"),
                new Course(3, "test course3"), new Course(4, "test course4")));
                
        assertThrows(TooMuchCoursesException.class, ()->studentService.update(student));
    }
    
    @Test 
    void update_shouldThrowGroupIsFullException_whenStudentsInGroupAreMoreThanMaxAllowed() {
        Student student = new Student(1, "A", "B");
        Group group = new Group(1, "testGroup");
        for(int i = 1; i == maxGroupSize; i++) {
            group.getStudents().add(new Student(i, String.valueOf(i), String.valueOf(i)));
        }
        group.getStudents().add(student);
        student.setGroup(group);
        
        assertThrows(GroupIsFullException.class, ()->studentService.update(student));
    }
    
    @Test
    void update_shouldThrowStudentAlreadyExistsException_whenRenameToOneAlreadyExistingInDB() {//TODO
        Student student = new Student(1, "A", "B");
        when(studentDao.getByName(student.getFirstName(), student.getLastName())).thenReturn(new Student(2, "A", "B"));
        assertThrows(StudentAlreadyExistsException.class, ()->studentService.update(student));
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
