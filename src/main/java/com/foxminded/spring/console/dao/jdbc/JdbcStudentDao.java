package com.foxminded.spring.console.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.model.Student;
import com.foxminded.spring.console.dao.StudentDao;

@Repository("studentDao")
public class JdbcStudentDao implements StudentDao {

    private static final String QUERY_ALL = "SELECT * FROM students";
    private static final String STUDENT_INSERTION = "INSERT INTO students (first_name, last_name, group_id) VALUES (?, ?, ?)";
    private static final String STUDENT_UPDATE = "UPDATE students SET group_id=?, first_name=?, last_name=?   WHERE student_id=?";
    private static final String STUDENT_DELETE_BY_ID = "DELETE FROM students WHERE student_id = ?";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcStudentDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public JdbcStudentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    RowMapper<Student> studentRowMapper = (rs, rowNum) -> {
        Student s = new Student();
        s.setId(rs.getInt("student_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setGroupId(rs.getInt("group_id"));
        return s;
    };

    @Override
    public List<Student> getAll() {
        return jdbcTemplate.query(QUERY_ALL, studentRowMapper);
    }

    @Override
    public void create(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(STUDENT_INSERTION, new String[] { "student_id" });
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setInt(3, student.getGroupId());
            return ps;
        }, keyHolder);

        student.setId(keyHolder.getKey().intValue());
    }

    @Override
    public void update(Student student) {
        jdbcTemplate.update(STUDENT_UPDATE, student.getGroupId(), student.getFirstName(), student.getLastName(),
                student.getId());
    }

    @Override
    public void delete(Student student) {
        jdbcTemplate.update(STUDENT_DELETE_BY_ID, student.getId());
    }
}