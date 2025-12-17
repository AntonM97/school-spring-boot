package com.foxminded.school.dao.jpa;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.model.Group;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAGroupDao implements GroupDao {

    @PersistenceContext
    private EntityManager em;

    public JPAGroupDao() {
    }

    @Override
    public List<Group> getAll() {
        return em.createNamedQuery("Group.queryAll", Group.class).getResultList();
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
        return em.createNamedQuery("Group.getGroupSmallerThan", Group.class).setParameter("count", studentsQuantity)
                .getResultList();
    }

    @Override
    public Group getByName(String name) {
        try {
            return em.createNamedQuery("Group.queryByName", Group.class).setParameter("name", name).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }

    }
}