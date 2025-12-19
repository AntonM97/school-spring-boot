package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.exceptions.TooMuchCoursesException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Transactional
public class StudentService {

    @Value("${generate-dummy-data.max-courses-per-student}")
    private int maxCoursePerStudent;
    @Value("${generate-dummy-data.max-group-size}")
    private int maxGroupSize;

    private StudentDao studentDao;
    private CourseDao courseDao;

    public StudentService(StudentDao studentDao, CourseDao courseDao) {
        this.studentDao = studentDao;
        this.courseDao = courseDao;
    }

    public List<Student> getAll() {
        return studentDao.getAll();
    }

    public void create(Student student) {
        log.debug(String.format("Attempt to create student %s", student.toString()));
        checkUniqueness(student);
        checkCoursesWithinLimits(student);
        checkGroupNotFull(student);
        studentDao.create(student);
        for (Course course : student.getCourses()) {
            addCourseToStudent(student.getId(), course.getId());
        }
    }

    public void update(Student student) {
        log.debug(String.format("Attempt to update student %s", student.toString()));
        checkUniqueness(student);
        checkCoursesWithinLimits(student);
        checkGroupNotFull(student);
        studentDao.update(student);
        log.debug(String.format("Attempt to update courses related to student %s", student.toString()));
        List<Course> savedCourses = courseDao.getByStudentId(student.getId());
        student.getCourses().stream().filter(c -> !savedCourses.contains(c))
                .forEach(c -> addCourseToStudent(student.getId(), c.getId()));
        savedCourses.stream().filter(c -> !student.getCourses().contains(c))
                .forEach(c -> removeCourseFromStudent(student.getId(), c.getId()));
    }

    public void deleteStudentById(int id) {
        log.debug(String.format("Attempt to delete student by id=%d", id));
        Student student = studentDao.getById(id);
        student.getCourses().clear();
        studentDao.delete(student);
    }

    public List<Student> getStudentsByCourse(Course course) {
        log.debug(String.format("Attempt to get students related to course %s", course.toString()));
        return studentDao.getByCourseId(course.getId());
    }

    public Student getById(int id) {
        log.debug(String.format("Attempt to get student by id=%d", id));
        return studentDao.getById(id);
    }
    
    public void addCourseToStudent(int studentId, int courseId) {
        Student student = studentDao.getById(studentId);
        Course course = courseDao.getById(courseId);
        student.getCourses().add(course);
    }
    
    public void removeCourseFromStudent(int studentId, int courseId) {
        Student student = studentDao.getById(studentId);
        Course course = courseDao.getById(courseId);
        student.getCourses().remove(course);
    }

    private void checkUniqueness(Student student) {
        Student existentStudent = studentDao.getByName(student.getFirstName(), student.getLastName());
        if (existentStudent != null && student.getId() != existentStudent.getId()) {
            log.debug(String.format("Student %s %s already exists.", student.getFirstName(), student.getLastName()));
            throw new NotUniqueEntityException(String.format("Student with name %s %s already exists.",
                    student.getFirstName(), student.getLastName()));
        }
    }

    private void checkGroupNotFull(Student student) {
        if (student.getGroup() != null && studentDao.getByGroupId(student.getGroup().getId()).size() == maxGroupSize) {
            log.debug(String.format("Can't add student to group %s because it already has %d students.",
                    student.getGroup().getName(), maxGroupSize));
            throw new GroupIsFullException(
                    String.format("Can't add a student. This group already has %d students.", maxGroupSize));
        }
    }

    private void checkCoursesWithinLimits(Student student) {
        if (student.getCourses().size() > maxCoursePerStudent) {
            log.debug(String.format("Student has %d courses, but maximum is %d", student.getCourses().size(),
                    maxCoursePerStudent));
            throw new TooMuchCoursesException(String.format("Student can't have more than %d courses but had %d",
                    maxCoursePerStudent, student.getCourses().size()));
        }
    }
}
