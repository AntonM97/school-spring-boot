package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Course;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseDao courseDao;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getAllCourses() {
        // given
        List<Course> expected = new ArrayList<>();
        expected.add(new Course(1, "test course"));
        when(courseDao.getAll()).thenReturn(expected);

        List<Course> actual = courseService.getAll();

        assertEquals(expected, actual);
    }

    @Test
    void create_shouldCheckIfNotExistAlready_whenAddsNewCourse() {
        Course course = new Course("CS");
        when(courseDao.getByName("CS")).thenReturn(null);

        courseService.create(course);

        verify(courseDao).create(course);
    }

    @Test
    void create_shouldThrowNotUniqueEntityException_whenAlreadyExists() {
        Course newCourse = new Course("CS");
        Course existingCourse = new Course(1, "CS");

        when(courseDao.getByName("CS")).thenReturn(existingCourse);

        Exception thrown = assertThrows(NotUniqueEntityException.class, () -> courseService.create(newCourse));
        assertTrue(thrown.getMessage().contains("Course with name CS already exists."));
        verify(courseDao, never()).create(any(Course.class));
    }
    
    @Test
    void update() {
        Course newCourse = new Course(1, "testCourse", "newTestDescription");
        
        when(courseDao.getByName("testCourse")).thenReturn(new Course(1, "testCourse", "oldTestDescription"));
        courseService.update(newCourse);
        
        verify(courseDao).update(newCourse);
    }

    @Test
    void update_shouldThrowNotUniqueEntityException_whenCourseWithGivenNameAlreadyExists() {
        Course courseUpdate = new Course(1, "CS");
        Course existingCourse = new Course(2, "CS");

        when(courseDao.getByName("CS")).thenReturn(existingCourse);

        Exception thrown = assertThrows(NotUniqueEntityException.class, () -> courseService.update(courseUpdate));
        assertTrue(thrown.getMessage().contains("Course with name CS already exists."));
        verify(courseDao, never()).update(any(Course.class));
    }

    @Test
    void delete() {
        Course course = new Course(1, "CS");

        courseService.delete(course);

        verify(courseDao).delete(course);
    }

    @Test
    void getByStudentId() {
        List<Course> expected = new ArrayList<>();
        expected.add(new Course(1, "test course"));
        when(courseDao.getByStudentId(1)).thenReturn(expected);

        List<Course> actual = courseService.getByStudentId(1);

        assertEquals(expected, actual);
    }
}
