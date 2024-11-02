package com.foxminded.school;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationRunner;

import com.foxminded.school.service.GeneratorService;

@Component
public class Application implements ApplicationRunner {

    private Menu menu;
    private GeneratorService generator;
    
    @Value("${generator.is-database-empty}")
    private boolean isDatabaseEmpty;
    @Value("${generator.groups-quantity}")
    private int groupsQuantity;
    @Value("${generator.students-quantity}")
    private int studentsQuantity;
    @Value("${generator.min-group-size}")
    private int minGroupSize;
    @Value("${generator.max-group-size}")
    private int maxGroupSize;
    @Value("${generator.max-courses-per-student}")
    private int maxCoursesPerStudent;

    public Application(Menu menu, GeneratorService generator) {
        this.menu = menu;
        this.generator = generator;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (isDatabaseEmpty) {
            generator.generate(groupsQuantity, studentsQuantity, minGroupSize, maxGroupSize,
                    maxCoursesPerStudent);
            isDatabaseEmpty = false;
        }
        menu.start();
    }
}
