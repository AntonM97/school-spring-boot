package com.foxminded.school.dao.jpa;

import java.util.ArrayList;
import java.util.List;


import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPACourseDao implements CourseDao {//TODO what to do with methods?

    private static final String QUERY_BY_NAME = "SELECT * FROM courses WHERE course_name = ?";
    
    private static final String QUERY_ALL = "SELECT * FROM courses";
    private static final String QUERY_BY_ID = "SELECT * FROM courses WHERE course_id=?";
    private static final String ADD_COURSE = "INSERT INTO courses (course_name, course_description) VALUES (?, ?)";
    private static final String COURSE_UPDATE = "UPDATE courses SET course_name=?, course_description=? WHERE course_id=?";
    private static final String COURSE_DELETE_BY_ID = "DELETE FROM courses WHERE course_id=?";
    private static final String QUERY_COURSES_OF_STUDENT = "SELECT * FROM  courses LEFT JOIN students_courses ON "
            + "courses.course_id = students_courses.course_id WHERE students_courses.student_id = ?";

    private EntityManager entityManager;

    public JPACourseDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    

    @Override
    public List<Course> getAll() {
        EntityTransaction transaction= entityManager.getTransaction();
        transaction.begin();
        return new ArrayList<Course>();
    }

    @Override
    public void create(Course course) {
        entityManager.persist(course);
    }

    @Override
    public void update(Course course) {
        entityManager.refresh(course);
    }

    @Override
    public void delete(Course course) {
        entityManager.remove(course);
    }

    @Override
    public List<Course> getByStudentId(int studentId) {
        return new ArrayList<Course>();
        
        //TODO return jdbcTemplate.query(QUERY_COURSES_OF_STUDENT, courseRowMapper, studentId);
    }

    @Override
    public Course getById(int id) {
        return entityManager.find(Course.class, id );
       /* try {
            
            return entityManager.get
                    jdbcTemplate.queryForObject(QUERY_BY_ID, courseRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Course with id=" + id + " wasn't found.");
            return null;
        }*/
    }

    @Override
    public Course getByName(String name) {
        
        return entityManager.find(null, name);
        /*try {
            return jdbcTemplate.queryForObject(QUERY_BY_NAME, courseRowMapper, name);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Course with name \"" + name + "\" wasn't found.");
            return null;
        }*/
    }

}
