package com.foxminded.school.service;

import java.util.List;

import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

public interface StudentService {

    boolean addStudent(String firstName, String lastName);

    boolean deleteStudentById(int id);

    Student checkIfExistById(int id);

    List<Student> getStudentsByCourse(Course course);

    Student getById(int id);

    boolean addStudentCourses(int studentId, int courseId);

    void removeStudentFromCourse(int studentId, int courseId);

    boolean tableIsEmpty();

}
