package com.foxminded.school;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationRunner;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.service.GeneratorService;

@Component
public class Application implements ApplicationRunner {

    private Menu menu;
    private GeneratorService generator;
    private StudentDao studentDao;
    private GroupDao groupDao;
    private CourseDao courseDao;

    public Application(Menu menu, GeneratorService generator, StudentDao studentDao, GroupDao groupDao,
            CourseDao courseDao) {
        this.menu = menu;
        this.generator = generator;
        this.studentDao = studentDao;
        this.groupDao = groupDao;
        this.courseDao = courseDao;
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
        return studentDao.countRowsInTable() == 0 && groupDao.countRowsInTable() == 0 && courseDao.countRowsInTable() == 0;
    }
}
