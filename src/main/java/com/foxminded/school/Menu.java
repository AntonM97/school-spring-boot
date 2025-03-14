package com.foxminded.school;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.foxminded.school.exceptions.GroupIsFullException;
import com.foxminded.school.exceptions.NotUniqueEntityException;
import com.foxminded.school.exceptions.TooMuchCoursesException;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;
import com.foxminded.school.service.CourseService;
import com.foxminded.school.service.GroupService;
import com.foxminded.school.service.StudentService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class Menu {

    private static final String NEW_LINE = System.lineSeparator();
    private static final String NO_STUDENT_PATTERN = "Student with id \"%d\" doesn't exist.";
    private static final String NO_SUCH_COURSE_PATTERN = "Course with id \"%d\" doesn't exist.";
    private static final String TOO_MANY_COURSES = "You can't add more than %d courses";
    private static final String WRITE_STUDENT_ID = "Write id of a student:";

    @Value("${generate-dummy-data.max-courses-per-student}")
    private int maxCoursePerStudent;
    @Value("${generate-dummy-data.max-group-size}")
    private int maxGroupSize;

    private GroupService groupService;
    private StudentService studentService;
    private CourseService courseService;
    private Scanner scanner;

    public Menu(GroupService groupService, StudentService studentService, CourseService courseService,
            Scanner scanner) {
        this.groupService = groupService;
        this.studentService = studentService;
        this.courseService = courseService;
        this.scanner = scanner;
    }

    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() {
        log.info("User entered the menu.");
        System.out.println(getHelp());

        String input = scanner.nextLine();
        log.info("User input \"" + input + "\"");
        while (!input.equals("exit")) {
            if (input.contains("a")) {
                findGroupSmallerThan();
            } else if (input.contains("b")) {
                getStudentsWithCourse();
            } else if (input.contains("c")) {
                addStudent();
            } else if (input.contains("d")) {
                deleteStudentById();
            } else if (input.contains("e")) {
                addStudentCourse();
            } else if (input.contains("f")) {
                deleteStudentCourse();
            } else {
                System.out.println("Input is not correct:\"" + input + "\"");
            }
            System.out.println(getHelp());
            input = scanner.nextLine();
        }
    }

    public void findGroupSmallerThan() {
        System.out.println("Groups smaller than (or equal):");
        int groupSize = scanner.nextInt();
        scanner.nextLine();
        log.info("User tries to find groups smaller than " + groupSize);

        List<Group> groups = groupService.getGroupsSmallerThan(groupSize);

        groups.stream().sorted(Comparator.comparing(Group::getId)).map(g -> g.getId() + " " + g.getName())
                .forEach(System.out::println);
    }

    public void addStudent() {
        System.out.println("Type first name of a student:");
        String firstName = scanner.nextLine();
        System.out.println("Type last name of a student:");
        String lastName = scanner.nextLine();
        Student student = new Student(firstName, lastName);
        try {
            studentService.create(student);
            System.out.println("Student " + firstName + " " + lastName + " was successfully added.");
            log.info("User added student " + student.toString());
        } catch (TooMuchCoursesException e) {
            System.out.printf("You can't add more than %d courses to student.", maxCoursePerStudent);
            log.info(
                    "User tried to add student with " + student.getCourses().size() + "courses: " + student.toString());
        } catch (GroupIsFullException e) {
            System.out.println("Group is already full and you can't add other students.");
            log.info("User tried to add student to the group " + student.getGroup() + " but it was already has "
                    + student.getGroup().getStudents().size() + "students.");
        } catch (NotUniqueEntityException e) {
            System.out.println("You are trying to add a student that already exists.");
            log.info("User tried to add a student " + student.toString() + " but it already exists.");
        }
    }

    public void deleteStudentById() {
        System.out.print(WRITE_STUDENT_ID);
        int studentId = scanner.nextInt();

        Student studentToDelete = studentService.getById(studentId);
        log.info("User tries to delete student with id" + studentId);
        if (studentToDelete != null) {
            String question = String.format("Are you sure that you want remove %d %s %s?  (y/n)%s",
                    studentToDelete.getId(), studentToDelete.getFirstName(), studentToDelete.getLastName(), NEW_LINE);
            System.out.println(question);
            String answer = scanner.next();
            if (answer.equals("y") || answer.equals("Y")) {
                studentService.deleteStudentById(studentId);
                log.info("User successfully deleted the student " + studentToDelete.toString());
                System.out.println("Student was successfully deleted.");
            }
        } else {
            log.info(String.format("Student %d searched by user wasn't found.", studentId));
            System.out.printf(NO_STUDENT_PATTERN, studentId);
        }
    }

    public void getStudentsWithCourse() {
        String formatting = "%d %s";
        List<Course> allCourses = courseService.getAll();
        String coursesOrderedById = allCourses.stream().sorted(Comparator.comparing(Course::getId))
                .map(c -> String.format(formatting, c.getId(), c.getName())).collect(Collectors.joining());
        System.out.println(coursesOrderedById);
        System.out.print("Type course number:");

        int courseId = scanner.nextInt();
        scanner.nextLine();
        log.info("User tries to get students with course having id=" + courseId);
        Optional<Course> checkedCourse = allCourses.stream().filter(c -> c.getId() == courseId).findAny();
        if (!checkedCourse.isEmpty()) {
            List<Student> students = studentService.getStudentsByCourse(checkedCourse.get());

            students.stream().map(s -> s.getFirstName() + " " + s.getLastName()).forEach(System.out::println);
        } else {
            System.out.printf(NO_SUCH_COURSE_PATTERN, courseId);
        }
    }

    public void addStudentCourse() {
        System.out.print(WRITE_STUDENT_ID);
        int studentId = scanner.nextInt();
        scanner.nextLine();
        log.info(String.format("User tries to add course to student with id=%d.", studentId));
        Student student = studentService.getById(studentId);
        if (student != null) {
            List<Course> frequentedAlready = courseService.getByStudentId(studentId);
            student.setCourses(frequentedAlready);
            System.out.println(student.getFirstName() + " " + student.getLastName() + " frequented:"
                    + frequentedAlready.stream().map(c -> c.getId() + c.getName() + " ").collect(Collectors.joining()));
            System.out.println("You can insert one of these:");

            List<Course> allCourses = courseService.getAll();

            allCourses.stream().filter(c -> !frequentedAlready.contains(c))
                    .sorted(Comparator.comparingInt(Course::getId)).map(c -> c.getId() + ". " + c.getName())
                    .forEach(System.out::println);
            int courseId = scanner.nextInt();
            scanner.nextLine();

            Course course = allCourses.stream().filter(c -> c.getId() == courseId).findAny().orElse(null);
            if (course != null) {
                try {
                    student.getCourses().add(course);
                    studentService.update(student);
                    log.info(
                            String.format("User added course %s to student %s", course.toString(), student.toString()));
                    System.out.println("student was added to course with success.");
                } catch (TooMuchCoursesException e) {
                    System.out.printf(TOO_MANY_COURSES, maxCoursePerStudent);
                    log.info(String.format("User tried to add more than %d courses.", maxCoursePerStudent));
                }
            } else {
                System.out.printf(NO_SUCH_COURSE_PATTERN, courseId);
            }
        } else {
            System.out.printf(NO_STUDENT_PATTERN, studentId);
        }
    }

    public void deleteStudentCourse() {
        System.out.print(WRITE_STUDENT_ID);
        int studentId = scanner.nextInt();
        log.info(String.format("User tries to remove course from student with id %d", studentId));
        Student student = studentService.getById(studentId);

        if (student != null) {
            List<Course> coursesOfStudent = courseService.getByStudentId(studentId);
            student.setCourses(coursesOfStudent);

            System.out.println("Already frequented:");
            coursesOfStudent.stream().map(c -> c.getId() + ". " + c.getName() + NEW_LINE).forEach(System.out::println);

            System.out.println("Which one should be removed?");
            int courseId = scanner.nextInt();
            scanner.nextLine();
            student.getCourses().removeIf(c -> c.getId() == courseId);
            studentService.update(student);
            log.info(String.format("User removed course with id=%d from student %s.", courseId, student.toString()));
        } else {
            System.out.printf(NO_STUDENT_PATTERN, studentId);
            log.info(String.format("Student with id=%d wasn't found.", studentId));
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
