package com.foxminded.school.dao;

import com.foxminded.school.model.Student;

public interface StudentDao extends GenericDao<Student> {
    
    void addStudentCourses(int studentId, int courseId);

    void removeStudentFromCourse(int studentId, int courseId);
}