package com.foxminded.school.dao.jpa;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAGroupDao implements GroupDao {//TODO what to do with methods?

    private static final String GROUP_INSERTION = "INSERT INTO groups(group_name) VALUES (?)";
    private static final String QUERY_ALL = "SELECT * FROM groups";
    private static final String QUERY_BY_NAME = "SELECT * FROM groups WHERE group_name = ?";
    private static final String QUERY_BY_ID = "SELECT * FROM groups WHERE group_id=?";
    private static final String GROUP_UPDATE = "UPDATE groups SET group_name = ? WHERE group_id = ?";
    private static final String GROUP_DELETE = "DELETE FROM groups WHERE group_id=?";
    private static final String GET_GROUP_SMALLER_THAN = "SELECT g.group_id, g.group_name, COUNT(s.student_id) "
            + "FROM groups g LEFT JOIN students s ON g.group_id=s.group_id GROUP BY g.group_id HAVING COUNT(s.student_id)<=?";

    @PersistenceContext
    private EntityManager em;
    private JdbcTemplate jdbcTemplate;

    public JPAGroupDao(JdbcTemplate jdbcTemplate) {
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
            log.debug("Group with id=" + id + " wasn't found.");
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
        return jdbcTemplate.query(GET_GROUP_SMALLER_THAN, groupRowMapper, studentsQuantity);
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

    @Override
    public <S extends Group> S save(S entity) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public <S extends Group> Iterable<S> saveAll(Iterable<S> entities) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Optional<Group> findById(Integer id) {
        // TODO Auto-generated method stub
        return Optional.empty();
    }

    @Override
    public boolean existsById(Integer id) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public Iterable<Group> findAll() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Iterable<Group> findAllById(Iterable<Integer> ids) {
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
    public void deleteAll(Iterable<? extends Group> entities) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void deleteAll() {
        // TODO Auto-generated method stub
        
    }
}