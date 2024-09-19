package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

@Service
public class StudentServiceImpl implements StudentService {

    private StudentDao studentDao;

    public StudentServiceImpl(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public boolean addStudent(String firstName, String lastName) {
        Student student = new Student(firstName, lastName);
        studentDao.create(student);
        return student.getId() != 0;
    }

    public boolean deleteStudentById(int id) {
        studentDao.deleteById(id);
        return false;
    }

    public Student checkIfExistById(int id) {
        return studentDao.getById(id);
    }

    public List<Student> getStudentsByCourse(Course course) {
        return studentDao.getByCourseId(course.getId());
    }

    public Student getById(int id) {
        return studentDao.getById(id);
    }

    public boolean addStudentCourses(int studentId, int courseId) {
        int affectedRows = studentDao.addStudentCourses(studentId, courseId);
        return affectedRows > 0;
    }

    public void removeStudentFromCourse(int studentId, int courseId) {
        studentDao.removeStudentFromCourse(studentId, courseId);
    }

    public boolean tableIsEmpty() {
        return studentDao.countRowsInTable() <= 0;
    }
}
