package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.exceptions.CourseAlreadyExistsException;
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

        List<Course> actual = courseService.getAllCourses();

        assertEquals(expected, actual);
    }

    @Test
    void create_shouldCheckIfNotExistAlready_whenAddsNewCourse() {
        Course course = new Course("CS");
        when(courseDao.getByName("CS")).thenReturn(new Course());

        courseService.create(course);

        verify(courseDao).create(course);
    }

    @Test
    void create_shouldNotAddCourse_whenAlreadyExists() {
        Course courseNew = new Course("CS");
        Course courseFromDB = new Course(1, "CS");
        
        when(courseDao.getByName("CS")).thenReturn(courseFromDB);
        
        assertThrows(CourseAlreadyExistsException.class, () -> courseService.create(courseNew));

    }

    @Test
    void update_shouldThrowCourseAlreadyExistsException_whenCourseWithGivenNameAlreadyExists() {
        Course courseUpdate = new Course(1, "CS");
        Course courseFromDB = new Course(2, "CS");

        when(courseDao.getByName("CS")).thenReturn(courseFromDB);

        assertThrows(CourseAlreadyExistsException.class, () -> courseService.update(courseUpdate));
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
