package com.foxminded.school.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.assertj.core.util.Arrays;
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

    @Test
    void getAllCourses() {
        // given
        List<Course> expected = new ArrayList<Course>();
        expected.add(new Course());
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
    void create_shouldNotAddCourse_whenAlreadyExists() {
        //given
        Course course = new Course("CS");
        when(courseDao.getByName("CS")).thenReturn(course);
        //when
        courseService.create(course);
        //then
        verify(courseDao).getByName("CS");
        verifyNoMoreInteractions(courseDao);
        
    }

    @Test
    void update_shouldNotUpdateCourse_whenCourseWithGivenNameAlreadyExists() {
        Course courseUpdate = new Course(1, "CS");
        Course courseFromDB = new Course(2, "CS");
        
        when(courseDao.getByName("CS")).thenReturn(courseFromDB);
        courseService.update(courseUpdate);
 
        verifyNoMoreInteractions(courseDao);
    }
    
    @Test
    void update_shouldUpdateCourse_whenCourseIdIsTheSame() {
        Course course = new Course(1, "CS");
        
        when(courseDao.getByName("CS")).thenReturn(course);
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
        List<Course> expected = new ArrayList<Course>();
        expected.add(new Course());
        when(courseDao.getByStudentId(1)).thenReturn(expected);
        
        List<Course> actual = courseService.getByStudentId(1);

        assertEquals(expected, actual);
    }
}
