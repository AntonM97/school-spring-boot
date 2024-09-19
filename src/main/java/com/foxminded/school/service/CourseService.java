package com.foxminded.school.service;

import java.util.List;

import com.foxminded.school.model.Course;

public interface CourseService {
    
    List<Course> getAllCourses();
    
    void create(Course course);
    
    void update(Course course);
    
    void delete(Course course);
    
    List<Course> getByStudentId(int id);
    
    boolean tableIsEmpty();

}
