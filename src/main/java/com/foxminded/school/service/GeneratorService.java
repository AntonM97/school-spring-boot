package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Service
public class GeneratorService {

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

    public void generate(int groupsQuantity, int studentsQuantity, int minGroupSize, int maxGroupSize,
            int maxCoursePerStudent) {
        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), studentsQuantity);
        students.stream().forEach(studentService::create);

        List<Group> groups = randomGenerator.generateGroups(groupsQuantity);
        groups.stream().forEach(groupService::create);

        randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);
        groups.stream().flatMap(g -> g.getStudents().stream()).forEach(s -> studentService.update(s));

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.stream().forEach(courseService::create);

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(students, courses,
                maxCoursePerStudent);
        studentsWithCourses
                .forEach(s -> studentService.update(s));
    }
}
