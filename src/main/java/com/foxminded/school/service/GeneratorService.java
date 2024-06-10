package com.foxminded.school.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.foxminded.school.ResourceFileReader;
import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;

@Service
public class GeneratorService implements Generator{

    private ResourceFileReader reader;
    private RandomGenerator randomGenerator;
    private StudentDao studentDao;

    public GeneratorService(ResourceFileReader reader, RandomGenerator randomGenerator, StudentDao studentDao,
            CourseDao courseDao, GroupDao groupDao) {
        this.reader = reader;
    }

    public void generate(int groupsQuantity, int studentsQuantity, int minGroupSize, int maxGroupSize,
            int courseQuantity, int maxCoursePerStudent) {
        randomGenerator.addStudentsToGroups(groups, students, minGroupSize, maxGroupSize);

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(studentDao.getAll(), courses, maxCoursePerStudent);
        studentsWithCourses
                .forEach(s -> s.getCourses().stream().forEach(c -> studentDao.addStudentCourses(s.getId(), c.getId())));
    }
}
