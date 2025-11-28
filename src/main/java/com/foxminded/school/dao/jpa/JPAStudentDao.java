package com.foxminded.school.dao.jpa;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.asm.Type;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.foxminded.school.dao.GroupDao;
import com.foxminded.school.dao.StudentDao;
import com.foxminded.school.model.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class JPAStudentDao implements StudentDao {// TODO solve the methods

    private static final String QUERY_ALL = "SELECT s FROM Student s";
    private static final String QUERY_BY_NAME = "SELECT s FROM Student s WHERE firstName= :firstName AND lastName = :lastName";
    private static final String QUERY_BY_COURSE_ID = "SELECT s FROM Student s JOIN "
            + "students_courses sc ON s.student_id = sc.student_id WHERE sc.course_id = ?";
    private static final String QUERY_BY_GROUP_ID = "SELECT s FROM Student s WHERE groupId = :groupId";
    private static final String INSERT_STUDENTS_COURSES = "INSERT INTO students_courses (student_id, course_id) VALUES (?, ?)";
    private static final String REMOVE_STUDENT_FROM_COURSE = "DELETE FROM students_courses WHERE student_id = ? AND course_id = ?";

    @PersistenceContext
    private EntityManager em;
    private GroupDao groupDao;

    public JPAStudentDao(EntityManager entityManager, GroupDao groupDao) {
        this.em = entityManager;
        this.groupDao = groupDao;
    }

    public JPAStudentDao() {
    }

    @Override
    public List<Student> getAll() {
        return em.createQuery(QUERY_ALL, Student.class).getResultList();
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
        return em.createQuery(QUERY_BY_COURSE_ID, Student.class).setParameter("course_id", courseId).getResultList();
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
        em.remove(getById(id));
    }

    @Override
    public int addStudentCourses(int studentId, int courseId) {
        return jdbcTemplate.update(INSERT_STUDENTS_COURSES, studentId, courseId);
    }

    @Override
    public void removeStudentFromCourse(int studentId, int courseId) {
        jdbcTemplate.update(REMOVE_STUDENT_FROM_COURSE, studentId, courseId);
    }

    @Override
    public Student getByName(String name, String lastName) {
        try {
            return em.createQuery(QUERY_BY_NAME, Student.class).setParameter("firstName", name)
                    .setParameter("lastName", lastName).getSingleResult();
        } catch (EmptyResultDataAccessException e) {
            log.debug(String.format("Student with name %s %s wasn't found.", name, lastName));
            return null;
        }
    }

    @Override
    public List<Student> getByGroupId(int groupId) {
        return em.createQuery(QUERY_BY_GROUP_ID, Student.class).setParameter("groupId", groupId).getResultList();
    }

}