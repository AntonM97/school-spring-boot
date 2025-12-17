package com.foxminded.school.dao.jpa;

import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAStudentDao implements StudentDao {

    @PersistenceContext
    private EntityManager em;

    public JPAStudentDao(EntityManager entityManager) {
        this.em = entityManager;
    }

    public JPAStudentDao() {
    }

    @Override
    public List<Student> getAll() {
        return em.createNamedQuery("Student.queryAll", Student.class).getResultList();
    }

    @Override
    public Student getById(int id) {
        try {
            return em.find(Student.class, id);
        } catch (EmptyResultDataAccessException e) {
            log.debug("Student with id=" + id + " wasn't found.");
            return null;
        }
    }

    @Override
    public List<Student> getByCourseId(int courseId) {
        return em.createNamedQuery("Student.queryByCourseId", Student.class).setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public void create(Student student) {
        em.persist(student);
    }

    @Override
    public void update(Student student) {
        em.merge(student);
    }

    @Override
    public void delete(Student student) {
        em.remove(student);
    }

    @Override
    public void deleteById(int id) {
        Student s = em.find(Student.class, id);
        em.remove(s);
    }

    @Override
    public Student getByName(String name, String lastName) {
        try {
            return em.createNamedQuery("Student.queryByName", Student.class).setParameter("firstName", name)
                    .setParameter("lastName", lastName).getSingleResult();
        } catch (NoResultException e) {
            log.debug(String.format("Student with name %s %s wasn't found.", name, lastName));
            return null;
        }
    }

    @Override
    public List<Student> getByGroupId(int groupId) {
        return em.createNamedQuery("Student.queryByGroupId", Student.class).setParameter("groupId", groupId)
                .getResultList();
    }
}