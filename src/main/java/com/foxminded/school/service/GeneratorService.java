package com.foxminded.school.service;

public interface GeneratorService {

    void generate(int groupsQuantity, int studentsQuantity, int minGroupSize, int maxGroupSize,
            int courseQuantity, int maxCoursePerStudent);
}
