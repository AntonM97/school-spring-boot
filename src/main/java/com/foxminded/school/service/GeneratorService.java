package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Service
public class GeneratorService {
    
    @Value("${generate-dammy-data.groups-quantity}")
    private int groupsQuantity;
    @Value("${generate-dammy-data.students-quantity}")
    private int studentsQuantity;
    @Value("${generate-dammy-data.min-group-size}")
    private int minGroupSize;
    @Value("${generate-dammy-data.max-group-size}")
    private int maxGroupSize;
    @Value("${generate-dammy-data.max-courses-per-student}")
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
        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), studentsQuantity);
        students.stream().forEach(studentService::create);

        List<Group> groups = randomGenerator.generateGroups(groupsQuantity);
        groups.stream().forEach(groupService::create);

        randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);
        groups.stream().flatMap(g -> g.getStudents().stream()).forEach(s -> {
            try {
                studentService.update(s);
            } catch (GroupIsFullException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        });

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.stream().forEach(courseService::create);

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(students, courses,
                maxCoursesPerStudent);
        studentsWithCourses
                .forEach(s -> {
                    try {
                        studentService.update(s);
                    } catch (GroupIsFullException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                });
    }
}
