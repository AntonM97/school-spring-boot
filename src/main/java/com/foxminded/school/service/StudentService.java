package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

@Service
public class StudentService {

    private StudentDao studentDao;
    private CourseDao courseDao;

    public StudentService(StudentDao studentDao, CourseDao courseDao) {
        this.studentDao = studentDao;
        this.courseDao = courseDao;
    }

    public List<Student> getAll() {
        return studentDao.getAll();
    }

    public void addStudent(String firstName, String lastName) {
        Student student = new Student(firstName, lastName);
        if (isUnique(student)) {
            studentDao.create(student);
            if(!student.getCourses().isEmpty()) {
                for(Course course: student.getCourses()) {
                    studentDao.addStudentCourses(student.getId(), course.getId());
                }
            }
        }
    }

    public void update(Student student) {
        studentDao.update(student);
        List<Course> currentCourses = student.getCourses();
        List<Course> savedCourses = courseDao.getByStudentId(student.getId());
        if(!currentCourses.equals(savedCourses) && currentCourses.size() > savedCourses.size()) {
            Course courseToAdd = currentCourses.stream().filter(c -> !savedCourses.contains(c)).findAny().get();
            studentDao.addStudentCourses(student.getId(), courseToAdd.getId());
        }else if(!currentCourses.equals(savedCourses) && currentCourses.size() < savedCourses.size()) {
            Course courseToRemove = savedCourses.stream().filter(c -> !currentCourses.contains(c)).findAny().get();
            studentDao.removeStudentFromCourse(student.getId(), courseToRemove.getId());
        }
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

    public boolean isUnique(Student student) {
        return studentDao.getByName(student.getFirstName(), student.getLastName()) == null;
    }
}
