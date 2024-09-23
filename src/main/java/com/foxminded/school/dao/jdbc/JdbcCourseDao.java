package com.foxminded.school.dao.jdbc;

import java.sql.PreparedStatement;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

@Repository
public class JdbcCourseDao implements CourseDao {

    private static final String QUERY_BY_NAME = "SELECT * FROM courses WHERE course_name = ?";
    private static final String QUERY_ALL = "SELECT * FROM courses";
    private static final String QUERY_BY_ID = "SELECT * FROM courses WHERE course_id=?";
    private static final String ADD_COURSE = "INSERT INTO courses (course_name, course_description) VALUES (?, ?)";
    private static final String COURSE_UPDATE = "UPDATE courses SET course_name=?, course_description=? WHERE course_id=?";
    private static final String COURSE_DELETE_BY_ID = "DELETE FROM courses WHERE course_id=?";
    private static final String QUERY_COURSES_OF_STUDENT = "SELECT * FROM  courses LEFT JOIN students_courses ON "
            + "courses.course_id = students_courses.course_id WHERE students_courses.student_id = ?";
    private static final String COUNT_ROWS = "SELECT COUNT(*) FROM courses";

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
    public Course create(Course course) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(ADD_COURSE, new String[] { "course_id" });
            ps.setString(1, course.getName());
            ps.setString(2, course.getDescription());
            return ps;
        }, keyHolder);

        course.setId(keyHolder.getKey().intValue());
        return course;
    }

    @Override
    public void update(Course course) {
        jdbcTemplate.update(COURSE_UPDATE, course.getName(), course.getDescription(), course.getId());
    }

    @Override
    public void delete(Course course) {
        jdbcTemplate.update(COURSE_DELETE_BY_ID, course.getId());
    }

    @Override
    public List<Course> getByStudentId(int studentId) {
        return jdbcTemplate.query(QUERY_COURSES_OF_STUDENT, courseRowMapper, studentId);
    }

    @Override
    public Course getById(int id) {
        return jdbcTemplate.queryForObject(QUERY_BY_ID, courseRowMapper, id);
    }

    @Override
    public Course getByName(String name) {
        return jdbcTemplate.queryForObject(QUERY_BY_NAME, courseRowMapper, name);
    }

    @Override
    public int countRowsInTable() {
        return jdbcTemplate.queryForObject(COUNT_ROWS, Integer.class);
    }
}
