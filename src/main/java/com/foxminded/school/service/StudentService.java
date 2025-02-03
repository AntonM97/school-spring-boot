package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Student;

@Service
public class StudentService {

    @Value("${generator.max-courses-per-student}")
    private int maxCoursePerStudent;
    @Value("${generator.max-group-size}")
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
        if (isUnique(student) && isGroupNotFull(student) && areCoursesWithinLimits(student)) {
            studentDao.create(student);
            for (Course course : student.getCourses()) {
                studentDao.addStudentCourses(student.getId(), course.getId());
            }
        }
    }

    public void update(Student student) throws GroupIsFullException {
        if (isUnique(student) && isGroupNotFull(student) && areCoursesWithinLimits(student)) {
            studentDao.update(student);
        } else {
            throw new GroupIsFullException();
        }
        List<Course> savedCourses = courseDao.getByStudentId(student.getId());
        student.getCourses().stream().filter(c -> !savedCourses.contains(c))
                .forEach(c -> studentDao.addStudentCourses(student.getId(), c.getId()));
        savedCourses.stream().filter(c -> !student.getCourses().contains(c))
                .forEach(c -> studentDao.removeStudentFromCourse(student.getId(), c.getId()));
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
        return studentDao.getByName(student.getFirstName(), student.getLastName()) == null;
    }
    
    private boolean isGroupNotFull(Student student) {
        List<Student> studentsFromDB = studentDao.getByGroupId(student.getGroup().getId());
        return student.getGroup() != null 
                && student.getGroup().getStudents().size() <= maxGroupSize 
                && ((studentsFromDB.contains(student) && studentsFromDB.size()<=maxGroupSize)
                        || (!studentsFromDB.contains(student) && studentsFromDB.size()<maxGroupSize));
    }
    
    private boolean areCoursesWithinLimits(Student student) {
        return student.getCourses().size() <= maxCoursePerStudent;
    }

}
