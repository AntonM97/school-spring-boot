package com.foxminded.spring.console.dao.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import com.foxminded.school.model.Course;
import com.foxminded.spring.console.dao.CourseDao;

@Repository("courseDao")
public class JdbcCourseDao implements CourseDao {

    public static final String FIND_BY_NAME = "select * from courses where course_name = ?";
    private static final String QUERY_ALL = "SELECT * FROM courses";
    private static final String ADD_COURSE = "INSERT INTO courses (course_name, course_description) VALUES (?, ?)";
    private static final String COURSE_UPDATE = "UPDATE courses SET course_name=?, course_description=? WHERE course_id=?";
    private static final String COURSE_DELETE_BY_ID = "DELETE FROM courses WHERE course_id=?";
    private static final String INSERT_STUDENTS_COURSES = "INSERT INTO students_courses (student_id, course_id) VALUES (?, ?)";
    private static final String QUERY_COURSES_OF_STUDENT = "SELECT courses.course_id, courses.course_name, courses.course_description "
            + "FROM  courses, students_courses " + "WHERE courses.course_id = students_courses.course_id "
            + "AND students_courses.student_id = ?";
    private static final String REMOVE_STUDENT_FROM_COURSE = "DELETE FROM students_courses WHERE student_id = ? AND course_id = ?";

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcCourseDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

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
        jdbcTemplate.update(COURSE_UPDATE, course.getName(), course.getDescription(), course.getId());
    }

    @Override
    public void delete(Course course) {
        jdbcTemplate.update(COURSE_DELETE_BY_ID, course.getId());
    }

    @Override
    public void addStudentCourses(int studentId, int courseId) {
        jdbcTemplate.update(INSERT_STUDENTS_COURSES, studentId, courseId);
    }

    @Override
    public void removeStudentFromCourse(int studentId, int courseId) {
        jdbcTemplate.update(REMOVE_STUDENT_FROM_COURSE, studentId, courseId);
    }

    @Override
    public List<Course> getStudentCourses(int studentId) {
        return jdbcTemplate.query(QUERY_COURSES_OF_STUDENT, courseRowMapper, studentId);
    }
}
