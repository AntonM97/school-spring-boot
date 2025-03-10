package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.exceptions.TooMuchCoursesException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

@Service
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
        if (isUnique(student) && (student.getGroup() == null || isGroupNotFull(student))
                && areCoursesWithinLimits(student)) {
            studentDao.create(student);
            for (Course course : student.getCourses()) {
                studentDao.addStudentCourses(student.getId(), course.getId());
            }
        }
    }

    public void update(Student student) {
        if (isUnique(student) && (student.getGroup() == null || isGroupNotFull(student))
                && areCoursesWithinLimits(student)) {
            studentDao.update(student);
            List<Course> savedCourses = courseDao.getByStudentId(student.getId());
            student.getCourses().stream().filter(c -> !savedCourses.contains(c))
                    .forEach(c -> studentDao.addStudentCourses(student.getId(), c.getId()));
            savedCourses.stream().filter(c -> !student.getCourses().contains(c))
                    .forEach(c -> studentDao.removeStudentFromCourse(student.getId(), c.getId()));
        }
    }

    public void deleteStudentById(int id) {
        studentDao.deleteById(id);
    }

    public List<Student> getStudentsByCourse(Course course) {
        return studentDao.getByCourseId(course.getId());
    }

    public Student getById(int id) {
        return studentDao.getById(id);
    }

    private boolean isUnique(Student student) {
        Student existentStudent = studentDao.getByName(student.getFirstName(), student.getLastName());
        if (existentStudent.getId() != 0 && student.getId() == existentStudent.getId()) {
            return true;
        } else if (existentStudent.getId() == 0) {
            return true;
        } else {
            throw new NotUniqueEntityException(String.format("Student with name %s %s already exists in database.",
                    student.getFirstName(), student.getLastName()));
        }
    }

    private boolean isGroupNotFull(Student student) {
        List<Student> existentStudents = studentDao.getByGroupId(student.getGroup().getId());
        if (student.getGroup().getStudents().size() <= maxGroupSize
                && ((existentStudents.contains(student) && existentStudents.size() <= maxGroupSize)
                        || (!existentStudents.contains(student) && existentStudents.size() < maxGroupSize))) {
            return true;
        } else {// TODO add log
            throw new GroupIsFullException(String.format("You can't add a student. This group already has %d students.",
                    existentStudents.size()));
        }
    }

    private boolean areCoursesWithinLimits(Student student) {
        if (student.getCourses().size() <= maxCoursePerStudent) {
            return true;
        } else {
            throw new TooMuchCoursesException(
                    String.format("Student can't have more than %d courses", maxCoursePerStudent));
        }
    }
}
