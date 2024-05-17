package com.foxminded.school.service;

import static org.hamcrest.CoreMatchers.any;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;

@SpringBootTest(classes = GeneratorService.class)
class GeneratorServiceTest {

    @MockBean
    CourseDao courseDao;
    @MockBean
    GroupDao groupDao;
    @MockBean
    StudentDao studentDao;
    
    @Autowired
    Generator generator;
    
    @Test
    void generate() {
        
        //when it use group create
        
        //when it use course create
        
        //when it use student create
        
        
        
        
        
        //when(groupDao.create(any(Group.class)));
            //Course course = getCourse();
            //when(courseDao.create(any(Course.class))).thenReturn(course);

            //CourseDto newCourseDto = CourseDto.builder().name("Math").description("Math Description").build();
            //CourseDto courseDto = courseService.create(newCourseDto);

            //assertNotNull(courseDto.getId());
            //assertEquals(newCourseDto.getName(), courseDto.getName());
            //assertEquals(newCourseDto.getDescription(), courseDto.getDescription());

            //verify(courseDao).create(any(Course.class));
        

        // rest of the tests
    }

}
