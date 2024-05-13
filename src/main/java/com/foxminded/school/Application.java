package com.foxminded.school;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationRunner;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;
import com.foxminded.school.service.RandomGenerator;

@Component
public class Application implements ApplicationRunner {

    private ResourceFileReader reader;
    private RandomGenerator randomGenerator;
    private StudentDao studentDao;
    private CourseDao courseDao;
    private GroupDao groupDao;
    private Menu menu;

    public Application(ResourceFileReader reader, RandomGenerator randomGenerator, StudentDao studentDao,
            CourseDao courseDao, GroupDao groupDao, Menu menu) {
        this.reader = reader;
        this.randomGenerator = randomGenerator;
        this.studentDao = studentDao;
        this.courseDao = courseDao;
        this.groupDao = groupDao;
        this.menu = menu;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (isDatabaseEmpty()) {
            generateRandomData();
        }        
        menu.start();
    }

    public void generateRandomData() {
        List<Group> groups = randomGenerator.generateGroups(10);
        groups.forEach(groupDao::create);

        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), 200);
        randomGenerator.addStudentsToGroups(groups, students, 10, 30);
        students.stream().forEach(studentDao::create);

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.forEach(courseDao::create);

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(studentDao.getAll(), courses, 3);
        studentsWithCourses
                .forEach(s -> s.getCourses().stream().forEach(c -> studentDao.addStudentCourses(s.getId(), c.getId())));
    }
    
    private boolean isDatabaseEmpty() {
        return false;//TODO finish method
    }
}
