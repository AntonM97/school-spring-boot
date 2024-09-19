package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

@Service
public class CourseServiceImpl implements CourseService{

    private CourseDao courseDao;

    public CourseServiceImpl(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    public List<Course> getAllCourses() {
        return courseDao.getAll();
    }

    public void create(Course course) {
        if (courseDao.getByName(course.getName()) == null) {
            courseDao.create(course);
        }
    }

    public void update(Course course) {
        courseDao.update(course);
    }

    public void delete(Course course) {
        courseDao.delete(course);
    }

    public List<Course> getByStudentId(int id) {
        return courseDao.getByStudentId(id);
    }

    public boolean tableIsEmpty() {
        return courseDao.countRowsInTable() <= 0;
    }
} 
