CREATE TABLE groups(
    group_id int NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_name varchar NOT NULL
);

CREATE TABLE students(
    student_id int NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id int,
    first_name varchar NOT NULL,
    last_name varchar NOT NULL
);

CREATE TABLE courses (
    course_id int NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_name varchar NOT NULL,
    course_description text
);

CREATE TABLE students_courses (
    student_id integer NOT NULL,
    course_id integer NOT NULL,
    CONSTRAINT attached_course UNIQUE (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses (course_id) ON DELETE CASCADE
);