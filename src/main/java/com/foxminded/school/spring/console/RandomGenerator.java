package com.foxminded.school.spring.console;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Component("randomDataGenerator")
public class RandomGenerator {

    private static final String FORMATTING_PATTERN = "%s%s-%02d";

    private static Random random = new Random();
    
    public List<Group> generateGroups(int quantity) {
        return Stream.generate(() -> new Group(generateGroupName())).limit(quantity).collect(Collectors.toList());
    }

    public String generateGroupName() {
        return String.format(FORMATTING_PATTERN, (char) (random.nextInt(26) + 'A'), (char) (random.nextInt(26) + 'A'),
                random.nextInt(99));
    }

    public List<Student> generateStudents(List<String> firstNames, List<String> lastNames, int quantity) {
        return Stream.generate(() -> {
            Student student = new Student();
            student.setFirstName(firstNames.get(random.nextInt(firstNames.size())));
            student.setLastName(lastNames.get(random.nextInt(lastNames.size())));
            return student;
        }).limit(quantity).collect(Collectors.toList());
    }

    public List<Course> generateCourses(List<String> courseName) {
        return courseName.stream().map(r -> {
            String[] lines = r.split("_");
            Course course = new Course();
            course.setName(lines[0]);
            course.setDescription(lines[1]);
            return course;
        }).collect(Collectors.toList());
    }

    public List<Group> addStudentsToGroups(List<Group> groups, List<Student> students, int min, int max) {
        students.forEach(s -> {
            int randomGroupIndex = random.nextInt(groups.size());
            Group g = groups.get(randomGroupIndex);
            g.getStudents().add(s);
        });

        for (Group g : groups) {
            while (g.getStudents().size() > max) {
                g.getStudents().remove(random.nextInt(g.getStudents().size()));
            }
            if (g.getStudents().size() < min) {
                g.getStudents().clear();
            }
        }

        return groups.stream().map(g -> {
            g.getStudents().stream().forEach(s -> s.setGroupId(g.getId()));
            return g;
        }).collect(Collectors.toList());
    }

    public List<Student> addCoursesToStudents(List<Student> students, List<Course> courses, int maxCoursesQuantity) {
        return students.stream().map(student -> {
            List<Course> selectedCourses = new ArrayList<>();
            Set<Integer> usedNumbers = new HashSet<>();
            int nextCourse;
            for (int i = 0; i < random.nextInt(maxCoursesQuantity) + 1; i++) {
                do {
                    nextCourse = random.nextInt(courses.size());
                } while (usedNumbers.contains(nextCourse));
                usedNumbers.add(nextCourse);
                selectedCourses.add(courses.get(nextCourse));
            }
            student.setCourses(selectedCourses);
            return student;
        }).collect(Collectors.toList());
    }
}