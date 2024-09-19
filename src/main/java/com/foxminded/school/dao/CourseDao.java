package com.foxminded.school.dao;

import java.util.List;

import com.foxminded.school.model.Course;

public interface CourseDao extends GenericDao<Course> {

    List<Course> getByStudentId(int studentId);
    
    Course getByName(String name);
}
