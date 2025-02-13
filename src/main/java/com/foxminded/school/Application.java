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

    @Value("${generate-dummy-data.enabled}")
    private boolean isDataGenerationEnabled;
    

    public Application(Menu menu, GeneratorService generator) {
        this.menu = menu;
        this.generator = generator;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (isDataGenerationEnabled) {
            generator.generate();
        }
        menu.start();
    }
}
