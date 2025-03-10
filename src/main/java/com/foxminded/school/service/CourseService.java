package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Course;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CourseService {

    private CourseDao courseDao;

    public CourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    public List<Course> getAll() {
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
        Course existingCourse = courseDao.getByName(course.getName());
        if (existingCourse != null && existingCourse.getId() == course.getId()) {
            return true;
        } else if (existingCourse == null) {
            return true;
        } else {
            log.trace("Tried to add course that already exists or modify the name to one already exists.");
            throw new NotUniqueEntityException(
                    String.format("Course with name %s already exists in database.", course.getName()));
        }
    }
}
