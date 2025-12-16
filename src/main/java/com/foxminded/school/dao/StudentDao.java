package com.foxminded.school.dao;

import java.util.List;

import com.foxminded.school.model.Student;

public interface StudentDao extends GenericDao<Student> {

    Student getByName(String name, String surname);

    List<Student> getByCourseId(int courseId);

    void deleteById(int id);

    List<Student> getByGroupId(int groupId);
}