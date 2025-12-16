package com.foxminded.school.dao.jpa;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAGroupDao implements GroupDao {

    private static final String QUERY_ALL = "SELECT g FROM Group g";
    private static final String QUERY_BY_NAME = "SELECT g FROM Group g WHERE name = :name";
    private static final String GET_GROUP_SMALLER_THAN = "SELECT g FROM Group g JOIN g.students s GROUP BY g HAVING COUNT(s.id) <= :count";

    @PersistenceContext
    private EntityManager em;

    public JPAGroupDao() {
    }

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
        return em.createQuery(GET_GROUP_SMALLER_THAN, Group.class).setParameter("count", studentsQuantity)
                .getResultList();
    }

    @Override
    public Group getByName(String name) {
        try {
            return em.createQuery(QUERY_BY_NAME, Group.class).setParameter("name", name).getSingleResult();
        }catch(NoResultException e) {
            return null;
        }
        
    }
}