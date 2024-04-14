package com.foxminded.school.spring.console.dao;

import java.util.List;

import com.foxminded.school.model.Course;

public interface CourseDao extends GenericDao<Course> {

    void addStudentCourses(int studentId, int courseId);

    void removeStudentFromCourse(int studentId, int courseId);

    List<Course> getStudentCourses(int studentId);
}
