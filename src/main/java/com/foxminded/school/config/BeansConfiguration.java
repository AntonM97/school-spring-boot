package com.foxminded.school.config;

import java.util.Scanner;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeansConfiguration {

    @Bean
    Scanner scanner() {
        return new Scanner(System.in);
    }
}
