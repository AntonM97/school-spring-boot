package com.foxminded.school;

import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Component
public class ApplicationRunner implements CommandLineRunner {

    private StudentDao studentDao;
    private CourseDao courseDao;
    private GroupDao groupDao;
    private Menu menu;
    
    public ApplicationRunner(StudentDao studentDao, CourseDao courseDao, GroupDao groupDao, Menu menu) {
        this.studentDao = studentDao;
        this.courseDao = courseDao;
        this.groupDao = groupDao;
        this.menu = menu;
    }
    
    @Override
    public void run(String... args) throws Exception {
        generateRandomData();
        menu.start();
    }
    
    public void generateRandomData() {
        ResourceFileReader reader = new ResourceFileReader();
        RandomGenerator randomGenerator = new RandomGenerator();
        List<Group> groups = randomGenerator.generateGroups(10);
        groups.forEach(g-> groupDao.create(g));

        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), 200);
        students.forEach(s-> studentDao.create(s));

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.forEach(c-> courseDao.create(c));

        List<Group> groupsWithStudents = randomGenerator.addStudentsToGroups(groups, students, 10, 30);
        groupsWithStudents.stream()
                .forEach(g -> g.getStudents().stream().forEach(s-> studentDao.update(s)));

        List<Student> studentsWithCourses = randomGenerator
                .addCoursesToStudents(studentDao.getAll(), courses, 3);
        studentsWithCourses.forEach(s -> s.getCourses().stream()
                .forEach(c -> studentDao.addStudentCourses(s.getId(), c.getId())));
    }

}
