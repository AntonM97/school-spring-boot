package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Service
public class GeneratorService {

    private ResourceFileReader reader;
    private RandomGenerator randomGenerator;
    private StudentDao studentDao;
    private CourseDao courseDao;
    private GroupDao groupDao;

    public GeneratorService(ResourceFileReader reader, RandomGenerator randomGenerator, StudentDao studentDao,
            CourseDao courseDao, GroupDao groupDao) {
        this.randomGenerator = randomGenerator;
        this.studentDao = studentDao;
        this.courseDao = courseDao;
        this.groupDao = groupDao;
        this.reader = reader;
    }

    public void generate(int groupsQuantity, int studentsQuantity, int minGroupSize, int maxGroupSize,
            int courseQuantity, int maxCoursePerStudent) {
        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), studentsQuantity);
        students.stream().forEach(studentDao::create);

        List<Group> groups = randomGenerator.generateGroups(groupsQuantity);
        groups.stream().forEach(groupDao::create);

        List<Group> groupsWithStudents = randomGenerator.addStudentsToGroups(groups, students, minGroupSize,
                maxGroupSize);
        groupsWithStudents.stream().flatMap(g -> g.getStudents().stream()).forEach(s -> groupDao.addStudentToGroup(s));

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.stream().forEach(courseDao::create);

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(students, courses,
                maxCoursePerStudent);
        studentsWithCourses
                .forEach(s -> s.getCourses().stream().forEach(c -> studentDao.addStudentCourses(s.getId(), c.getId())));
    }
}
