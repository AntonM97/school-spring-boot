package com.foxminded.school.exceptions;

public class CourseAlreadyExistsException extends ServiceException {

    private static final long serialVersionUID = 3819548922866474772L;

    public CourseAlreadyExistsException() {
        super();
    }

    public CourseAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public CourseAlreadyExistsException(String message) {
        super(message);
    }

    public CourseAlreadyExistsException(Throwable cause) {
        super(cause);
    }

}
