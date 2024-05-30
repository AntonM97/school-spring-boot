package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

@Service
public class CourseService {
    
    private ResourceFileReader reader;
    private RandomGenerator randomGenerator;
    private CourseDao courseDao;
    
    public CourseService(RandomGenerator randomGenerator, CourseDao courseDao, ResourceFileReader reader){
        this.courseDao = courseDao;
        this.randomGenerator = randomGenerator;
        this.reader = reader;
    }
    
    public void generateCourse() {
        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.forEach(courseDao::create);
    }

}
