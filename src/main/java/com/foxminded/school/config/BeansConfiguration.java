package com.foxminded.school.config;

import java.util.Scanner;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class BeansConfiguration {

    @Bean
    Scanner scanner() {
        return new Scanner(System.in);
    }
}
