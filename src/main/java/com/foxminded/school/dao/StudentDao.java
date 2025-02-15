package com.foxminded.school.dao;

import java.util.List;

import com.foxminded.school.model.Student;

public interface StudentDao extends GenericDao<Student> {

    Student getByName(String name, String surname);

    List<Student> getByCourseId(int courseId);

    void deleteById(int id);

    int addStudentCourses(int studentId, int courseId);

    void removeStudentFromCourse(int studentId, int courseId);
    
    List<Student> getByGroupId(int groupId);
}