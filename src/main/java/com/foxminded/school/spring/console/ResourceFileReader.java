package com.foxminded.school.spring.console;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class ResourceFileReader {

    private static final String NEW_LINE = System.lineSeparator();

    public String readToString(String fileName) {
        InputStream inputStream = checkInput(fileName);
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).lines()
                .collect(Collectors.joining(NEW_LINE));
    }

    public List<String> readToList(String fileName) {
        InputStream inputStream = checkInput(fileName);
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).lines()
                .collect(Collectors.toList());
    }

    private InputStream checkInput(String fileName) {
        if (fileName == null) {
            throw new IllegalArgumentException("Input is Null");
        }
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName);
        if (inputStream == null) {
            throw new IllegalArgumentException("file not found!");
        } else {
            return inputStream;
        }
    }
}