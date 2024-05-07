package com.foxminded.school.dao.jdbc;

import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

@Repository
public class JdbcGroupDao implements GroupDao {

    private static final String GROUP_INSERTION = "INSERT INTO groups(group_name) VALUES (?)";
    private static final String QUERY_ALL = "SELECT * FROM groups";
    private static final String QUERY_BY_ID = "SELECT * FROM groups WHERE group_id=?";
    private static final String GROUP_UPDATE = "UPDATE groups SET group_name = ? WHERE group_id = ?";
    private static final String GROUP_DELETE = "DELETE FROM groups WHERE group_id=?";
    private static final String GET_GROUP_SMALLER_THAN = "SELECT g.group_id, g.group_name, s.student_q "
            + "FROM groups g LEFT JOIN (SELECT group_id, COUNT(student_id) student_q FROM students GROUP BY group_id) s "
            + "ON g.group_id=s.group_id WHERE student_q <= ?";

    private JdbcTemplate jdbcTemplate;

    public JdbcGroupDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public RowMapper<Group> groupRowMapper = (rs, rowNum) -> {
        Group group = new Group();
        group.setId(rs.getInt("group_id"));
        group.setName(rs.getString("group_name"));
        return group;
    };

    @Override
    public List<Group> getAll() {
        return jdbcTemplate.query(QUERY_ALL, groupRowMapper);
    }
    
    @Override
    public Group getById(int id) {
        return jdbcTemplate.queryForObject(QUERY_BY_ID, groupRowMapper, id);
    }

    @Override
    public void create(Group group) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(GROUP_INSERTION, new String[] { "group_id" });
            ps.setString(1, group.getName());
            return ps;
        }, keyHolder);

        group.setId(keyHolder.getKey().intValue());
    }

    @Override
    public void update(Group group) {
        jdbcTemplate.update(GROUP_UPDATE, group.getName(), group.getId());
    }

    @Override
    public void delete(Group group) {
        jdbcTemplate.update(GROUP_DELETE, group.getId());
    }

    @Override
    public Map<Group, Integer> getGroupSmallerThan(int studentsQuantity) {
        Map<Group, Integer> groups = new HashMap<>();
        SqlRowSet rs = jdbcTemplate.queryForRowSet(GET_GROUP_SMALLER_THAN, studentsQuantity);
        while (rs.next()) {
            groups.put(new Group(rs.getInt("group_id"), rs.getString("group_name")), rs.getInt("student_q"));
        }
        return groups;
    }

}