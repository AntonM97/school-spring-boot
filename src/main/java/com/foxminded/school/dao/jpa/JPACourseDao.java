package com.foxminded.school.dao.jpa;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

import jakarta.persistence.EntityManager;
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
    public List<Course> getByStudentId(int studentId) {
        return jdbcTemplate.query(QUERY_COURSES_OF_STUDENT, courseRowMapper, studentId);
    }

    @Override
    public Course getById(int id) {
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

    @Override
    public <S extends Course> S save(S entity) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public <S extends Course> Iterable<S> saveAll(Iterable<S> entities) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Optional<Course> findById(Integer id) {
        // TODO Auto-generated method stub
        return Optional.empty();
    }

    @Override
    public boolean existsById(Integer id) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public Iterable<Course> findAll() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Iterable<Course> findAllById(Iterable<Integer> ids) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public long count() {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public void deleteById(Integer id) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void deleteAllById(Iterable<? extends Integer> ids) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void deleteAll(Iterable<? extends Course> entities) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void deleteAll() {
        // TODO Auto-generated method stub
        
    }
}
