package com.foxminded.school.spring.console;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;
import com.foxminded.school.spring.console.dao.CourseDao;
import com.foxminded.school.spring.console.dao.GroupDao;
import com.foxminded.school.spring.console.dao.StudentDao;

@Component("menu")
public class Menu {

    private static final String NEW_LINE = System.lineSeparator();
    private static final String NO_STUDENT_PATTERN = "Student with id \"%d\" doesn't exist.";
    private static final String NO_COURSE_PATTERN = "Course with id \"%d\" doesn't exist.";

    @Autowired private GroupDao groupDao;
    @Autowired private StudentDao studentDao;
    @Autowired private CourseDao courseDao;
    private Scanner scanner;
    
    
    public Menu() { 
    }

    public Menu(Scanner scanner) {
        this.scanner = scanner;
    }
    
    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() throws SQLException {
        System.out.println(getHelp());

        String input = scanner.nextLine();
        while (!input.equals("exit")) {
            if (input.contains("a")) {
                getSmallestGroups(groupDao, studentDao, scanner);
            } else if (input.contains("b")) {
                getStudentsWithCourse(courseDao, studentDao, scanner);
            } else if (input.contains("c")) {
                addStudent(studentDao, scanner);
            } else if (input.contains("d")) {
                deleteStudentById(studentDao, scanner);
            } else if (input.contains("e")) {
                addStudentCourse(courseDao, scanner, studentDao);
            } else if (input.contains("f")) {
                deleteStudentCourse(studentDao, courseDao, scanner);
            } else {
                System.out.println("Input is not correct:\"" + input + "\"");
            }
            System.out.println(getHelp());
            input = scanner.nextLine();
        }
    }

    public void getSmallestGroups(GroupDao groupDao, StudentDao studentDao, Scanner scanner) {
        List<Group> groups = groupDao.getAll();
        List<Student> students = studentDao.getAll();

        List<Group> groupsWithStudents = groups.stream().map(g -> {
            List<Student> studentsWithGroupId = students.stream().filter(s -> s.getGroupId() == g.getId())
                    .collect(Collectors.toList());
            g.setStudents(studentsWithGroupId);
            return g;
        }).collect(Collectors.toList());

        System.out.println("Groups smaller than (or equal):");
        int maxGroupSize = scanner.nextInt();

        List<Group> selectedGroups = groupsWithStudents.stream().filter(g -> g.getStudents().size() <= maxGroupSize)
                .collect(Collectors.toList());

        selectedGroups.stream().map(g -> g.getId() + " " + g.getName() + " " + g.getStudents().size())
                .forEach(System.out::println);
    }

    public void getStudentsWithCourse(CourseDao courseDao, StudentDao studentDao, Scanner scanner) throws SQLException {
        String formatting = "%d %s";
        List<Course> allCourses = courseDao.getAll();
        allCourses.stream().sorted(Comparator.comparing(Course::getId))
                .map(c -> String.format(formatting, c.getId(), c.getName())).forEach(System.out::println);

        System.out.print("Type course number:");
        int courseId = scanner.nextInt();
        scanner.nextLine();
        if (allCourses.stream().anyMatch(c -> c.getId() == courseId)) {
            List<Student> studentsWithCourses = studentDao.getAll().stream().map(s -> {
                s.setCourses(courseDao.getStudentCourses(s.getId()));
                return s;
            }).collect(Collectors.toList());

            studentsWithCourses.stream().filter(s -> s.getCourses().stream().anyMatch(c -> c.getId() == courseId))
                    .map(s -> s.getFirstName() + " " + s.getLastName()).forEach(System.out::println);
        } else {
            System.out.printf(NO_COURSE_PATTERN, courseId);
        }
    }

    public void addStudent(StudentDao studentDao, Scanner scanner) {
        Student student = new Student();

        System.out.println("Type first name of a student:");
        String firstName = scanner.nextLine();
        student.setFirstName(firstName);

        System.out.println("Type last name of a student:");
        String lastName = scanner.nextLine();
        student.setLastName(lastName);

        studentDao.create(student);
        System.out.println(
                "Student " + student.getFirstName() + " " + student.getLastName() + " was successfully added.");
    }

    public void deleteStudentById(StudentDao studentDao, Scanner scanner) {
        List<Student> students = studentDao.getAll();
        System.out.print("Write id of a student:");
        int studentId = scanner.nextInt();
        Student studentToDelete = students.stream().filter(s -> s.getId() == studentId).findAny().orElse(null);
        if (studentToDelete != null) {
            String question = String.format("Are you sure that you want remove %d %s %s?  (y/n)%s",
                    studentToDelete.getId(), studentToDelete.getFirstName(), studentToDelete.getLastName(), NEW_LINE);
            System.out.println(question);
            String answer = scanner.next();
            if (answer.equals("y") || answer.equals("Y")) {
                studentDao.delete(studentToDelete);
                System.out.println("Student was successfully deleted.");
            }
        } else {
            System.out.printf(NO_STUDENT_PATTERN, studentId);
        }
    }
//TODO fix add student to course
    public void addStudentCourse(CourseDao courseDao, Scanner scanner, StudentDao studentDao) throws SQLException {
        System.out.print("Write id of a student:");
        int studentId = scanner.nextInt();
        Student student = studentDao.getAll().stream().filter(s -> s.getId() == studentId).findAny().orElse(null);

        if (student != null) {
            List<Course> frequentedAlready = courseDao.getStudentCourses(studentId);
            System.out.println(student.getFirstName() + " "+ student.getLastName()+" frequented:"
                    + frequentedAlready.stream().map(c -> c.getId() + c.getName() + " ").collect(Collectors.joining()));
            System.out.println("You can insert one of these:");
            List<Course> allCourses = courseDao.getAll();
            allCourses.stream().filter(c -> !frequentedAlready.contains(c))
                    .sorted(Comparator.comparingInt(Course::getId)).map(c -> c.getId() + ". " + c.getName())
                    .forEach(System.out::println);
            int courseId = scanner.nextInt();
            Course course = allCourses.stream().filter(c -> c.getId() == courseId).findAny().orElse(null);
            if (course != null) {
                courseDao.addStudentCourses(studentId, courseId);
                System.out.println("student was added to course with success.");
            } else {
                System.out.printf(NO_COURSE_PATTERN, courseId);
            }
        } else {
            System.out.printf(NO_STUDENT_PATTERN, studentId);
        }
    }

    public void deleteStudentCourse(StudentDao studentDao, CourseDao courseDao, Scanner scanner) throws SQLException {
        System.out.print("Write id of a student:");
        int studentId = scanner.nextInt();
        Student student = studentDao.getAll().stream().filter(s -> s.getId() == studentId).findAny().orElse(null);
        if (student != null) {
            List<Course> coursesOfStudent = courseDao.getStudentCourses(studentId);

            System.out.println("Already frequented:");
            coursesOfStudent.stream().map(c -> c.getId() + ". " + c.getName() + NEW_LINE).forEach(System.out::println);

            System.out.println("Which one should be removed?");
            int courseId = scanner.nextInt();
            courseDao.removeStudentFromCourse(studentId, courseId);
        } else {
            System.out.printf(NO_STUDENT_PATTERN, studentId);
        }
    }

    public String getHelp() {
        return "Digit character of command you want then press ENTER and follow instructions" + NEW_LINE
                + "a. Find all groups with less or equals student count" + NEW_LINE
                + "b. Find all students related to course with given name" + NEW_LINE + "c. Add new student" + NEW_LINE
                + "d. Delete student by STUDENT_ID" + NEW_LINE + "e. Add a student to the course (from a list)"
                + NEW_LINE + "f. Remove the student from one of his or her courses";
    }
}
