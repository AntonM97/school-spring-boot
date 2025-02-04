package com.foxminded.school.exceptions;

public class StudentAlreadyExistsException extends ServiceException {

    private static final long serialVersionUID = 2081612078167241536L;

    public StudentAlreadyExistsException() {
        super();
    }

    public StudentAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public StudentAlreadyExistsException(String message) {
        super(message);
    }

    public StudentAlreadyExistsException(Throwable cause) {
        super(cause);
    }
}
