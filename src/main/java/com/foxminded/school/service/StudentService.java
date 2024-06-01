package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Student;

@Service
public class StudentService {
    
    private StudentDao studentDao;
    private RandomGenerator randomGenerator;
    private ResourceFileReader reader;
    
    public StudentService(StudentDao studentDao, RandomGenerator randomGenerator) {
        this.studentDao = studentDao;
        this.randomGenerator = randomGenerator;
    }
    
    public void GenerateStudents(int number) {
        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), number);
        students.stream().forEach(studentDao::create);
    }
}
