package com.foxminded.school.dao.jpa;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPACourseDao implements CourseDao {

    @PersistenceContext
    private EntityManager em;

    public JPACourseDao(EntityManager entityManager) {
        this.em = entityManager;
    }

    @Override
    public List<Course> getAll() {
        TypedQuery<Course> query = em.createNamedQuery("Course.queryAll", Course.class);
        return query.getResultList();
    }

    @Override
    public void create(Course course) {
        em.persist(course);
    }

    @Override
    public void update(Course course) {
        em.merge(course);
    }

    @Override
    public void delete(Course course) {
        em.remove(course);
    }

    @Override
    public List<Course> getByStudentId(int studentId) {
        return em.createNamedQuery("Course.queryCoursesOfStudent", Course.class).setParameter("id", studentId).getResultList();
    }

    @Override
    public Course getById(int id) {
        return em.find(Course.class, id);
    }

    @Override
    public Course getByName(String name) {
        try {
            return em.createNamedQuery("Course.queryByName", Course.class).setParameter("name", name).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
