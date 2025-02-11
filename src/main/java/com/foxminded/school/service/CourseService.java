package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

@Service
public class CourseService {

    private CourseDao courseDao;

    public CourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    public List<Course> getAllCourses() {
        return courseDao.getAll();
    }

    public void create(Course course) {
        if (isUnique(course)) {
            courseDao.create(course);
        }
    }

    public void update(Course course) {
        if (isUnique(course)) {
            courseDao.update(course);
        }
    }

    public void delete(Course course) {
        courseDao.delete(course);
    }

    public List<Course> getByStudentId(int studentId) {
        return courseDao.getByStudentId(studentId);
    }

    private boolean isUnique(Course course) {
        Course courseFromDB = courseDao.getByName(course.getName());
        if (course.getId() != 0) {
            return courseFromDB.getId() == course.getId();
        } else {
            return courseFromDB == null;
        }
    }
}
