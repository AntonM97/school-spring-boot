package com.foxminded.school.service;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;

@SpringBootTest(classes = GeneratorServiceImpl.class)
class GeneratorServiceImplTest {

    @MockBean
    CourseDao courseDao;
    @MockBean
    GroupDao groupDao;
    @MockBean
    StudentDao studentDao;
    @MockBean
    RandomGenerator randomGenerator;
    
    @Autowired
    GeneratorService generatorService;
    
    @Test
    void generate() {
        int groupsQ = 10;
        int studentsQ = 200;
        int minGroupSize = 10;
        int maxGroupSize = 30;
        int courseQuantity = 10;
        int maxCoursePerStudent = 3;
        
        generatorService.generate(groupsQ, studentsQ, minGroupSize, 
                maxGroupSize, courseQuantity, maxCoursePerStudent);
        
        //verify(courseDao).create(); TODO
    }

}
