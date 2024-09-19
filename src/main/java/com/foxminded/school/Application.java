package com.foxminded.school;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationRunner;

import com.foxminded.school.service.CourseService;
import com.foxminded.school.service.GeneratorService;
import com.foxminded.school.service.GroupService;
import com.foxminded.school.service.StudentService;

@Component
public class Application implements ApplicationRunner {

    private Menu menu;
    private GeneratorService generator;
    private StudentService studentService;
    private GroupService groupService;
    private CourseService courseService;

    public Application(Menu menu, GeneratorService generator, StudentService studentService, GroupService groupService,
            CourseService courseService) {
        this.menu = menu;
        this.generator = generator;
        this.studentService = studentService;
        this.groupService = groupService;
        this.courseService = courseService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (isDatabaseEmpty()) {
            int groupsQuantity = 10;
            int studentsQuantity = 200;
            int minGroupSize = 10;
            int maxGroupSize = 30;
            int coursesQuantity = 10;
            int maxCoursesPerStudent = 3;

            generator.generate(groupsQuantity, studentsQuantity, minGroupSize, maxGroupSize, coursesQuantity,
                    maxCoursesPerStudent);
        }
        menu.start();
    }

    private boolean isDatabaseEmpty() {
        return studentService.tableIsEmpty() && groupService.tableIsEmpty() && courseService.tableIsEmpty();
    }
}
