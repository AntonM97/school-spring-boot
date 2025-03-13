package com.foxminded.school.dao.jdbc;

import java.sql.PreparedStatement;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JdbcGroupDao implements GroupDao {

    private static final String GROUP_INSERTION = "INSERT INTO groups(group_name) VALUES (?)";
    private static final String QUERY_ALL = "SELECT * FROM groups";
    private static final String QUERY_BY_NAME = "SELECT * FROM groups WHERE group_name = ?";
    private static final String QUERY_BY_ID = "SELECT * FROM groups WHERE group_id=?";
    private static final String GROUP_UPDATE = "UPDATE groups SET group_name = ? WHERE group_id = ?";
    private static final String GROUP_DELETE = "DELETE FROM groups WHERE group_id=?";
    private static final String GET_GROUP_SMALLER_THAN = "SELECT g.group_id, g.group_name, COUNT(s.student_id) "
            + "FROM groups g LEFT JOIN students s ON g.group_id=s.group_id GROUP BY g.group_id HAVING COUNT(s.student_id)<=?";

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
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_ID, groupRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Group with id=" + id + "wasn't found.");
            return null;
        }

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
    public List<Group> getGroupSmallerThanOrEqual(int studentsQuantity) {
        List<Group> groups = jdbcTemplate.query(GET_GROUP_SMALLER_THAN, groupRowMapper, studentsQuantity);
        log.trace("GroupDao.getGroupsSmallerThanOrEqual(" + studentsQuantity + ") returns List<Group> of size "
                + groups.size() + ".");
        return groups;
    }

    @Override
    public Group getByName(String name) {
        try {
            return jdbcTemplate.queryForObject(QUERY_BY_NAME, groupRowMapper, name);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Group with name " + name + " wasn't found.");
            return null;
        }
    }
}