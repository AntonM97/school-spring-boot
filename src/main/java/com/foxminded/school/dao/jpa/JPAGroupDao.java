package com.foxminded.school.dao.jpa;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAGroupDao implements GroupDao {// TODO what to do with methods?

    private static final String QUERY_ALL = "SELECT g FROM Group g";
    private static final String QUERY_BY_NAME = "SELECT g FROM Group g WHERE name = :name";
    private static final String GET_GROUP_SMALLER_THAN = "SELECT g.group_id, g.group_name, COUNT(s.student_id) "
            + "FROM groups g LEFT JOIN students s ON g.group_id=s.group_id GROUP BY g.group_id HAVING COUNT(s.student_id)<=?";

    @PersistenceContext
    private EntityManager em;

    public JPAGroupDao() {
    }

    public RowMapper<Group> groupRowMapper = (rs, rowNum) -> {
        Group group = new Group();
        group.setId(rs.getInt("group_id"));
        group.setName(rs.getString("group_name"));
        return group;
    };

    @Override
    public List<Group> getAll() {
        return em.createQuery(QUERY_ALL, Group.class).getResultList();
    }

    @Override
    public Group getById(int id) {
        return em.find(Group.class, id);
    }

    @Override
    public void create(Group group) {
        em.persist(group);
    }

    @Override
    public void update(Group group) {
        em.merge(group);
    }

    @Override
    public void delete(Group group) {
        em.remove(group);
    }

    @Override
    public List<Group> getGroupSmallerThanOrEqual(int studentsQuantity) {
        return em.createQuery(GET_GROUP_SMALLER_THAN, Group.class).setParameter("count", studentsQuantity);
    }

    @Override
    public Group getByName(String name) {
        return em.createQuery(QUERY_BY_NAME, Group.class).setParameter("name", name).getSingleResult();
    }
}