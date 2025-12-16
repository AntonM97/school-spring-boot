package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Course;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Transactional
public class CourseService {

    private CourseDao courseDao;

    public CourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    public List<Course> getAll() {
        return courseDao.getAll();
    }

    public void create(Course course) {
        log.debug(String.format("Attempt to create course %s", course.toString()));
        checkUniqueness(course);
        courseDao.create(course);

    }

    public void update(Course course) {
        log.debug(String.format("Attempt to update course %s", course.toString()));
        checkUniqueness(course);
        courseDao.update(course);
    }

    public void delete(Course course) {
        log.debug(String.format("Attempt to delete course %s", course.toString()));
        courseDao.delete(course);
    }

    public List<Course> getByStudentId(int studentId) {
        log.debug(String.format("Attempt to get course by id=%d", studentId));
        return courseDao.getByStudentId(studentId);
    }

    private void checkUniqueness(Course course) {
        Course existingCourse = courseDao.getByName(course.getName());
        if (existingCourse != null && existingCourse.getId() != course.getId()) {
            log.trace("Tried to add course that already exists or modify the name to one that already exists.");
            throw new NotUniqueEntityException(String.format("Course with name %s already exists.", course.getName()));
        }
    }
}
