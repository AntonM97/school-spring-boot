package com.foxminded.school.spring.console.dao.jdbc;

import java.sql.PreparedStatement;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.model.Group;
import com.foxminded.school.spring.console.dao.GroupDao;

@Repository("groupDao")
public class JdbcGroupDao implements GroupDao {

    private static final String GROUP_INSERTION = "INSERT INTO groups(group_name) VALUES (?)";
    private static final String QUERY_ALL = "SELECT * FROM groups";
    private static final String GROUP_UPDATE = "UPDATE groups SET group_name = ? WHERE group_id = ?";
    private static final String GROUP_DELETE = "DELETE FROM groups WHERE group_id=?";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcGroupDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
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
}