package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class GeneratorService {

    @Value("${generate-dummy-data.groups-quantity}")
    private int groupsQuantity;
    @Value("${generate-dummy-data.students-quantity}")
    private int studentsQuantity;
    @Value("${generate-dummy-data.min-group-size}")
    private int minGroupSize;
    @Value("${generate-dummy-data.max-group-size}")
    private int maxGroupSize;
    @Value("${generate-dummy-data.max-courses-per-student}")
    private int maxCoursesPerStudent;

    private ResourceFileReader reader;
    private RandomGenerator randomGenerator;
    private StudentService studentService;
    private CourseService courseService;
    private GroupService groupService;

    public GeneratorService(ResourceFileReader reader, RandomGenerator randomGenerator, StudentService studentService,
            CourseService courseService, GroupService groupService) {
        this.randomGenerator = randomGenerator;
        this.studentService = studentService;
        this.courseService = courseService;
        this.groupService = groupService;
        this.reader = reader;
    }

    public void generate() {
        log.debug("Started data generation.");
        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), studentsQuantity);
        for (Student s : students) {
            try {
                studentService.create(s);
            } catch (NotUniqueEntityException e) {
                log.debug("Student with name " + s.getFirstName() + " " + s.getLastName() + " already exists.");
                continue;
            }
        }
        log.debug("Finished students generation.");
        List<Group> groups = randomGenerator.generateGroups(groupsQuantity);
        groups.stream().forEach(groupService::create);
        log.debug("Finished generation of groups.");

        randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);
        log.debug("Finished distribution of students into groups.");

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        for (Course c : courses) {
            try {
                courseService.create(c);
            } catch (NotUniqueEntityException e) {
                log.debug("Course with name " + c.getName() + " already exists.");
                continue;
            }
        }
        log.debug("Finished courses generation");
        randomGenerator.addCoursesToStudents(students, courses, maxCoursesPerStudent);
        students.forEach(s -> studentService.update(s));
        log.debug("Finished distribution of courses to students.");
    }
}
