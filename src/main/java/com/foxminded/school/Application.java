package com.foxminded.school;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationRunner;

import com.foxminded.school.service.Generator;
import com.foxminded.school.service.GeneratorService;

@Component
public class Application implements ApplicationRunner {

    private Menu menu;
    private Generator generator;

    public Application(Menu menu, Generator generator) {
        this.menu = menu;
        this.generator = generator;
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
        return false;// TODO finish method
    }
}
