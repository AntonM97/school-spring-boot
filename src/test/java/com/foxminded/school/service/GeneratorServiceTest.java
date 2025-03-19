package com.foxminded.school.service;

import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@ExtendWith(MockitoExtension.class)
class GeneratorServiceTest {

    private int groupsQuantity = 1;
    private int studentsQuantity = 1;
    private int minGroupSize = 1;
    private int maxGroupSize = 3;
    private int maxCoursesPerStudent = 3;

    @Mock
    CourseService courseService;
    @Mock
    GroupService groupService;
    @Mock
    StudentService studentService;
    @Mock
    RandomGenerator randomGenerator;
    @Mock
    ResourceFileReader reader;

    @InjectMocks
    GeneratorService generatorService;

    @Test
    void generate() {
        setField(generatorService, "groupsQuantity", groupsQuantity);
        setField(generatorService, "studentsQuantity", studentsQuantity);
        setField(generatorService, "minGroupSize", minGroupSize);
        setField(generatorService, "maxGroupSize", maxGroupSize);
        setField(generatorService, "maxCoursesPerStudent", maxCoursesPerStudent);

        List<String> firstNames = Arrays.asList("A");
        List<String> lastNames = Arrays.asList("B");
        when(reader.readToList("first_names.txt")).thenReturn(firstNames);
        when(reader.readToList("second_names.txt")).thenReturn(lastNames);

        Student student = new Student(1, "A", "B");
        List<Student> students = Arrays.asList(student);
        when(randomGenerator.generateStudents(firstNames, lastNames, studentsQuantity)).thenReturn(students);

        List<String> courseNames = Arrays.asList("TestCourse_TestDescription");
        when(reader.readToList("courses.txt")).thenReturn(courseNames);

        Group group = new Group(1, "AF-23");
        student.setGroup(group);
        group.getStudents().add(student);
        List<Group> groups = Arrays.asList(group);
        when(randomGenerator.generateGroups(groupsQuantity)).thenReturn(groups);

        Course course = new Course(1, "TestCourse", "TestDescription");
        List<Course> courses = Arrays.asList(course);
        student.getCourses().add(course);
        when(randomGenerator.generateCourses(courseNames)).thenReturn(courses);
        when(randomGenerator.addCoursesToStudents(students, courses, maxCoursesPerStudent)).thenReturn(students);

        generatorService.generate();

        verify(studentService).create(student);
        verify(groupService).create(group);
        verify(randomGenerator).addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);
        verify(courseService).create(course);
        verify(randomGenerator).addCoursesToStudents(students, courses, maxCoursesPerStudent);
        verify(studentService).update(student);
    }
}
