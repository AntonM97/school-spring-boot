package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.exceptions.StudentAlreadyExistsException;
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
        if (isUnique(student) && (student.getGroup() == null || isGroupNotFull(student)) && areCoursesWithinLimits(student)) {
            studentDao.create(student);
            for (Course course : student.getCourses()) {
                studentDao.addStudentCourses(student.getId(), course.getId());
            }
        }
    }

    public void update(Student student) {
        if (isUnique(student) && (student.getGroup() == null || isGroupNotFull(student)) && areCoursesWithinLimits(student)) {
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

    public Student checkIfExistById(int id) {
        return studentDao.getById(id);
    }

    public List<Student> getStudentsByCourse(Course course) {
        return studentDao.getByCourseId(course.getId());
    }

    public Student getById(int id) {
        return studentDao.getById(id);
    }

    private boolean isUnique(Student student) {
        Student studentFromDB = studentDao.getByName(student.getFirstName(), student.getLastName());
        if (studentFromDB == null || (student.getId() != 0 && student.getId() == studentFromDB.getId())) {
            return true;
        } else {
            throw new StudentAlreadyExistsException();
        }
    }

    private boolean isGroupNotFull(Student student) {
        List<Student> studentsFromDB = studentDao.getByGroupId(student.getGroup().getId());
        if (student.getGroup() != null && student.getGroup().getStudents().size() <= maxGroupSize
                && ((studentsFromDB.contains(student) && studentsFromDB.size() <= maxGroupSize)
                        || (!studentsFromDB.contains(student) && studentsFromDB.size() < maxGroupSize))) {
            return true;
        } else {
            throw new GroupIsFullException();
        }
    }

    private boolean areCoursesWithinLimits(Student student) {
        if (student.getCourses().size() <= maxCoursePerStudent) {
            return true;
        } else {
            throw new TooMuchCoursesException();
        }
    }

    public void setMaxGroupSize(int size) {
        this.maxGroupSize = size;
    }

    public void setMaxCoursesPerStudent(int size) {
        this.maxCoursePerStudent = size;
    }
}
