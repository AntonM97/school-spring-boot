package com.foxminded.school.dao.jpa;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.asm.Type;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Student;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAStudentDao implements StudentDao {//TODO solve the methods

    private static final String QUERY_ALL = "SELECT * FROM students";
    private static final String QUERY_BY_ID = "SELECT * FROM students WHERE student_id=?";
    private static final String QUERY_BY_NAME = "SELECT * FROM students WHERE first_name=? AND last_name = ?";
    private static final String QUERY_BY_COURSE_ID = "SELECT s.student_id, s.group_id, s.first_name, s.last_name FROM students s "
            + "JOIN students_courses sc ON s.student_id = sc.student_id WHERE sc.course_id = ?";
    private static final String QUERY_BY_GROUP_ID = "SELECT * FROM students WHERE group_id = ?";
    private static final String STUDENT_INSERTION = "INSERT INTO students (first_name, last_name, group_id) VALUES (?, ?, ?)";
    private static final String STUDENT_UPDATE = "UPDATE students SET first_name=?, last_name=?, group_id=?  WHERE student_id=?";
    private static final String STUDENT_DELETE_BY_ID = "DELETE FROM students WHERE student_id = ?";
    private static final String INSERT_STUDENTS_COURSES = "INSERT INTO students_courses (student_id, course_id) VALUES (?, ?)";
    private static final String REMOVE_STUDENT_FROM_COURSE = "DELETE FROM students_courses WHERE student_id = ? AND course_id = ?";

    private JdbcTemplate jdbcTemplate;
    private GroupDao groupDao;

    public JPAStudentDao(JdbcTemplate jdbcTemplate, GroupDao groupDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.groupDao = groupDao;
    }

    RowMapper<Student> studentRowMapper = (rs, rowNum) -> {
        Student s = new Student();
        s.setId(rs.getInt("student_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        if (rs.getInt("group_id") != 0) {
            s.setGroup(groupDao.getById(rs.getInt("group_id")));
        }
        return s;
    };

    @Override
    public List<Student> getAll() {
        return jdbcTemplate.query(QUERY_ALL, studentRowMapper);
    }

    @Override
    public Student getById(int id) {
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_ID, studentRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Student with id=" + id + " wasn't found.");
            return null;
        }
    }

    @Override
    public List<Student> getByCourseId(int courseId) {
        return jdbcTemplate.query(QUERY_BY_COURSE_ID, studentRowMapper, courseId);
    }

    @Override
    public void create(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(STUDENT_INSERTION, new String[] { "student_id" });
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            if (student.getGroup() == null) {
                ps.setNull(3, Type.INT);
            } else {
                ps.setInt(3, student.getGroup().getId());
            }
            return ps;
        }, keyHolder);

        student.setId(keyHolder.getKey().intValue());
    }

    @Override
    public void update(Student student) {
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(STUDENT_UPDATE);
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            if (student.getGroup() == null) {
                ps.setNull(3, Type.INT);
            } else {
                ps.setInt(3, student.getGroup().getId());
            }
            ps.setInt(4, student.getId());
            return ps;
        });
    }

    @Override
    public void delete(Student student) {
        jdbcTemplate.update(STUDENT_DELETE_BY_ID, student.getId());
    }

    @Override
    public void deleteById(int id) {
        jdbcTemplate.update(STUDENT_DELETE_BY_ID, id);
    }

    @Override
    public int addStudentCourses(int studentId, int courseId) {
        return jdbcTemplate.update(INSERT_STUDENTS_COURSES, studentId, courseId);
    }

    @Override
    public void removeStudentFromCourse(int studentId, int courseId) {
        jdbcTemplate.update(REMOVE_STUDENT_FROM_COURSE, studentId, courseId);
    }

    @Override
    public Student getByName(String name, String surname) {
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_NAME, studentRowMapper, name, surname);
        } catch (EmptyResultDataAccessException e) {
            log.debug(String.format("Student with name %s %s wasn't found.", name, surname));
            return null;
        }
    }

    @Override
    public List<Student> getByGroupId(int groupId) {
        return jdbcTemplate.query(QUERY_BY_GROUP_ID, studentRowMapper, groupId);
    }

    @Override
    public <S extends Student> S save(S entity) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public <S extends Student> Iterable<S> saveAll(Iterable<S> entities) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Optional<Student> findById(Integer id) {
        // TODO Auto-generated method stub
        return Optional.empty();
    }

    @Override
    public boolean existsById(Integer id) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public Iterable<Student> findAll() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Iterable<Student> findAllById(Iterable<Integer> ids) {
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
    public void deleteAll(Iterable<? extends Student> entities) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void deleteAll() {
        // TODO Auto-generated method stub
        
    }
}