package com.foxminded.school.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student {

    private int id;
    private String firstName;
    private String secondName;
    private Integer groupId;
    private List<Course> courses = new ArrayList<>();

    public Student() {
    }

    public Student(int id, String firstName, String lastName) {
        this.id = id;
        this.firstName = firstName;
        this.secondName = lastName;
    }

    public Student(int id, String firstName, String lastName, Integer groupId) {
        this.id = id;
        this.firstName = firstName;
        this.secondName = lastName;
        this.groupId = groupId;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> frequentedCourses) {
        this.courses = frequentedCourses;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return secondName;
    }

    public void setLastName(String secondName) {
        this.secondName = secondName;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, id, secondName);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Student other = (Student) obj;
        return id == other.id && firstName.equals(other.firstName) && secondName.equals(other.secondName);
    }

}