package com.foxminded.school.dao.jpa;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.CourseDao;
import com.foxminded.school.model.Course;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPACourseDao implements CourseDao {// TODO what to do with methods?

    private static final String QUERY_BY_NAME = "SELECT c FROM Course c WHERE c.name = :name";
    private static final String QUERY_ALL = "SELECT c FROM Course c";
    private static final String QUERY_COURSES_OF_STUDENT = "SELECT c FROM Course c JOIN c.students s WHERE s.studentId = :studentId";//TODO rewrite request

    @PersistenceContext
    private EntityManager em;

    public JPACourseDao(EntityManager entityManager) {
        this.em = entityManager;
    }

    @Override
    public List<Course> getAll() {
        TypedQuery<Course> query = em.createQuery(QUERY_ALL, Course.class);
        return query.getResultList();
    }

    @Override
    public void create(Course course) {
        em.persist(course);
    }

    @Override
    public void update(Course course) {//TODO check control of lifecycle
        em.refresh(course);
    }

    @Override
    public void delete(Course course) {
        em.remove(course);
    }

    @Override
    public List<Course> getByStudentId(int studentId) {
        return em.createQuery(QUERY_COURSES_OF_STUDENT, Course.class).setParameter("studentId", studentId).getResultList();
    }

    @Override
    public Course getById(int id) {
        return em.find(Course.class, id);
    }

    @Override
    public Course getByName(String name) {
        try {
            return em.createQuery(QUERY_BY_NAME, Course.class).setParameter("name", name).getSingleResult();
        }catch(NoResultException e) {
            return null;
        }
    }

}
