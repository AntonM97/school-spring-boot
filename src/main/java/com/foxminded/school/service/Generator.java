package com.foxminded.school.service;

public interface Generator {

    void generate(int groupsQuantity, int studentsQuantity, int minGroupSize, int maxGroupSize,
            int courseQuantity, int maxCoursePerStudent);
}
