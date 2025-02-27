package com.foxminded.school.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.exceptions.CourseAlreadyExistsException;
import com.foxminded.school.exceptions.GroupAlreadyExistsException;
import com.foxminded.school.exceptions.StudentAlreadyExistsException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Service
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
        List<Student> students = studentService.getAll();
/*        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), studentsQuantity);
        students.stream().forEach(s -> {
            try {
                studentService.create(s);
            } catch (StudentAlreadyExistsException e) {
            }
        });

        List<Group> groups = randomGenerator.generateGroups(groupsQuantity);
        groups.stream().forEach(g -> {
            try {
                groupService.create(g);
            } catch (GroupAlreadyExistsException e) {
            }
        });
*/
        List<Group> groups = groupService.getAll();
        randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.stream().forEach(c->{
            try {
                courseService.create(c);
            }catch(CourseAlreadyExistsException e) {
            }
        });

        randomGenerator.addCoursesToStudents(students, courses, maxCoursesPerStudent);
        students.forEach(s -> studentService.update(s));
    }
}
