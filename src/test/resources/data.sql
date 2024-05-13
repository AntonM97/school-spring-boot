INSERT INTO groups (group_name) VALUES ('G');

INSERT INTO courses (course_name) VALUES ('C');
INSERT INTO courses (course_name, course_description) VALUES ('C2', 'description');

INSERT INTO students (first_name, last_name, group_id) VALUES ('A', 'A', 1);
INSERT INTO students (first_name, last_name) VALUES ('S', 'S');

INSERT INTO students_courses (course_id, student_id) VALUES (1, 1);