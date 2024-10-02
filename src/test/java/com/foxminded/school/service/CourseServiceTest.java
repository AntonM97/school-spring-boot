package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseDao courseDao;

    @InjectMocks
    private CourseService courseService;

    @BeforeEach
    private void setUp() {
        courseDao = mock(CourseDao.class);
        courseService = new CourseService(courseDao);
    }

    @Test
    void getAllCourses() {
        // given
        List<Course> expected = new ArrayList<Course>();
        when(courseDao.getAll()).thenReturn(expected);

        List<Course> actual = courseService.getAllCourses();

        assertEquals(expected, actual);
    }

    @Test
    void create_shouldCheckIfNotExistAlready_whenAddsNewCourse() {
        Course course = new Course("CS");

        courseService.create(course);

        verify(courseDao).getByName("CS");
        verify(courseDao).create(course);
    }

    @Test
    void update() {
        Course course = new Course(1, "CS");

        courseService.update(course);

        verify(courseDao).update(course);
    }

    @Test
    void delete() {
        Course course = new Course(1, "CS");

        courseService.delete(course);

        verify(courseDao).delete(course);
    }

    @Test
    void getByStudentId() {
        courseService.getByStudentId(1);

        verify(courseDao).getByStudentId(1);
    }
}
