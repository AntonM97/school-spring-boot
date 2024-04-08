package com.foxminded.school;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import javax.sql.DataSource;

import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import com.foxminded.school.model.Course;
import com.foxminded.school.model.Group;
import com.foxminded.school.model.Student;
import com.foxminded.spring.console.Menu;
import com.foxminded.spring.console.RandomGenerator;
import com.foxminded.spring.console.ResourceFileReader;
import com.foxminded.spring.console.SpringJdbcConfiguration;
import com.foxminded.spring.console.dao.CourseDao;
import com.foxminded.spring.console.dao.GroupDao;
import com.foxminded.spring.console.dao.StudentDao;
import com.foxminded.spring.console.dao.jdbc.JdbcCourseDao;
import com.foxminded.spring.console.dao.jdbc.JdbcGroupDao;
import com.foxminded.spring.console.dao.jdbc.JdbcStudentDao;

import ch.qos.logback.classic.Logger;

@SpringBootApplication
public class SqlSchoolSpringJdbcApplication implements CommandLineRunner {
    
    private static org.slf4j.Logger LOG = LoggerFactory
            .getLogger(SqlSchoolSpringJdbcApplication.class);
    
	public static void main(String[] args)  {
	    LOG.info("STARTING THE APPLICATION");
		SpringApplication.run(SqlSchoolSpringJdbcApplication.class, args);
		LOG.info("APPLICATION FINISHED");
	}

    @Override
    public void run(String... args) throws Exception {
        System.out.println("EHEHEHEHEH!!");
        ApplicationContext ctx = new AnnotationConfigApplicationContext(SpringJdbcConfiguration.class);
        ResourceFileReader reader = new ResourceFileReader();
        
        JdbcTemplate jdbcTemplate = new JdbcTemplate(ctx.getBean("dataSource", DataSource.class));
        jdbcTemplate.execute(reader.readToString("schema.sql"));
        generateRandomData(reader, ctx);
        Scanner scanner = new Scanner(System.in);
        Menu menu = ctx.getBean("menu", Menu.class);
        menu.setScanner(scanner);
        menu.start();
    }
	
    
    public static void generateRandomData(ResourceFileReader reader, ApplicationContext context) {
        RandomGenerator randomGenerator = new RandomGenerator();
        List<Group> groups = randomGenerator.generateGroups(10);
        groups.forEach(context.getBean("groupDao", GroupDao.class)::create);

        List<Student> students = randomGenerator.generateStudents(reader.readToList("first_names.txt"),
                reader.readToList("second_names.txt"), 200);
        students.forEach(context.getBean("studentDao", StudentDao.class)::create);

        List<Course> courses = randomGenerator.generateCourses(reader.readToList("courses.txt"));
        courses.forEach(context.getBean("courseDao", CourseDao.class)::create);//TODO return id
        //TODO look how to do batch update
        List<Group> groupsWithStudents = randomGenerator.addStudentsToGroups(groups, students, 10, 30);
        groupsWithStudents.stream().forEach(g -> g.getStudents().stream().forEach(context.getBean("studentDao", StudentDao.class)::update));

        List<Student> studentsWithCourses = randomGenerator.addCoursesToStudents(context.getBean("studentDao", StudentDao.class).getAll(), courses, 3);
        studentsWithCourses
                .forEach(s -> s.getCourses().stream().forEach(c -> context.getBean("courseDao", CourseDao.class).addStudentCourses(s.getId(), c.getId())));
    }

}
