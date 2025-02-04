package com.foxminded.school.exceptions;

public class TooMuchCoursesException extends ServiceException {

    private static final long serialVersionUID = -6060302833945655972L;

    public TooMuchCoursesException() {
    }

    public TooMuchCoursesException(String message) {
        super(message);
    }

    public TooMuchCoursesException(Throwable cause) {
        initCause(cause);
    }

    public TooMuchCoursesException(String message, Throwable cause) {
        super(message, cause);
    }

}
