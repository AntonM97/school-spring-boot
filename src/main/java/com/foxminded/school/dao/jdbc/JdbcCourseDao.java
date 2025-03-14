package com.foxminded.school.dao.jdbc;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JdbcCourseDao implements CourseDao {

    private static final String QUERY_BY_NAME = "SELECT * FROM courses WHERE course_name = ?";
    private static final String QUERY_ALL = "SELECT * FROM courses";
    private static final String QUERY_BY_ID = "SELECT * FROM courses WHERE course_id=?";
    private static final String ADD_COURSE = "INSERT INTO courses (course_name, course_description) VALUES (?, ?)";
    private static final String COURSE_UPDATE = "UPDATE courses SET course_name=?, course_description=? WHERE course_id=?";
    private static final String COURSE_DELETE_BY_ID = "DELETE FROM courses WHERE course_id=?";
    private static final String QUERY_COURSES_OF_STUDENT = "SELECT * FROM  courses LEFT JOIN students_courses ON "
            + "courses.course_id = students_courses.course_id WHERE students_courses.student_id = ?";

    private final JdbcTemplate jdbcTemplate;

    public JdbcCourseDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public RowMapper<Course> courseRowMapper = (rs, rowNum) -> {
        Course course = new Course();
        course.setId(rs.getInt("course_id"));
        course.setName(rs.getString("course_name"));
        course.setDescription(rs.getString("course_description"));
        return course;
    };

    @Override
    public List<Course> getAll() {
        return jdbcTemplate.query(QUERY_ALL, courseRowMapper);
    }

    @Override
    public void create(Course course) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(ADD_COURSE, new String[] { "course_id" });
            ps.setString(1, course.getName());
            ps.setString(2, course.getDescription());
            return ps;
        }, keyHolder);

        course.setId(keyHolder.getKey().intValue());
    }

    @Override
    public void update(Course course) {
        log.trace("Tried to update course " + course.toString() + ".");
        jdbcTemplate.update(COURSE_UPDATE, course.getName(), course.getDescription(), course.getId());
    }

    @Override
    public void delete(Course course) {
        log.debug("Tried to delete course " + course.toString() + ".");
        jdbcTemplate.update(COURSE_DELETE_BY_ID, course.getId());
    }

    @Override
    public List<Course> getByStudentId(int studentId) {
        log.debug("Course requested by studentId=" + studentId + ".");
        try {
            return jdbcTemplate.query(QUERY_COURSES_OF_STUDENT, courseRowMapper, studentId);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Courses related to student with id=" + studentId + " wasn't found.");
            return new ArrayList<>();
        }

    }

    @Override
    public Course getById(int id) {
        log.debug("Course with id " + id + " was requested.");
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_ID, courseRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Course with id=" + id + " wasn't found.");
            return null;
        }

    }

    @Override
    public Course getByName(String name) {
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_NAME, courseRowMapper, name);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Course with name \"" + name + "\" wasn't found.");
            return null;
        }
    }
}
