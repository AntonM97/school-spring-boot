package com.foxminded.school.service;

import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

class GeneratorServiceTest {

    CourseDao courseDao;
    GroupDao groupDao;
    StudentDao studentDao;
    RandomGenerator randomGenerator;
    ResourceFileReader reader;

    GeneratorService generatorService;

    @BeforeEach
    public void setUp() {
        courseDao = mock(CourseDao.class);
        groupDao = mock(GroupDao.class);
        studentDao = mock(StudentDao.class);
        randomGenerator = mock(RandomGenerator.class);
        reader = mock(ResourceFileReader.class);
        generatorService = new GeneratorService(reader, randomGenerator, studentDao, courseDao, groupDao);
    }

    @Test
    void generate() {
        int groupsQ = 1;
        int studentsQ = 1;
        int minGroupSize = 1;
        int maxGroupSize = 30;
        int courseQ = 1;
        int maxCoursePerStudent = 3;

        List<String> firstNames = Arrays.asList("A");
        List<String> lastNames = Arrays.asList("B");
        List<String> courseNames = Arrays.asList("DS_testDescription");

        Student student = new Student(1, "A", "B");
        List<Student> students = Arrays.asList(student);
        when(reader.readToList("first_names.txt")).thenReturn(firstNames);
        when(reader.readToList("second_names.txt")).thenReturn(lastNames);
        when(randomGenerator.generateStudents(firstNames, lastNames, studentsQ)).thenReturn(students);

        when(reader.readToList("courses.txt")).thenReturn(courseNames);

        Group group = new Group(1, "AF-23");
        student.setGroup(group);
        group.getStudents().add(student);
        List<Group> groups = Arrays.asList(group);
        when(randomGenerator.generateGroups(groupsQ)).thenReturn(groups);

        Course course = new Course(1, "TestCourse");
        List<Course> courses = Arrays.asList(course);
        student.getCourses().add(course);
        when(reader.readToList("courses.txt")).thenReturn(courseNames);
        when(randomGenerator.generateCourses(courseNames)).thenReturn(courses);
        when(randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize)).thenReturn(groups);
        when(courseDao.create(course)).thenReturn(course);
        when(randomGenerator.addCoursesToStudents(students, courses, maxCoursePerStudent)).thenReturn(students);

        generatorService.generate(groupsQ, studentsQ, minGroupSize, maxGroupSize, courseQ, maxCoursePerStudent);

        verify(studentDao).create(student);
        verify(groupDao).create(group);
        verify(randomGenerator).addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);
        verify(groupDao).addStudentToGroup(student);
        verify(courseDao).create(course);
        verify(randomGenerator).addCoursesToStudents(students, courses, maxCoursePerStudent);
        verify(studentDao).addStudentCourses(student.getId(), course.getId());
    }

}
