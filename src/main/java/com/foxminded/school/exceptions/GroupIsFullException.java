package com.foxminded.school.exceptions;

public class GroupIsFullException extends ServiceException {

    private static final long serialVersionUID = -3938951642045990240L;

    public GroupIsFullException() {
    }

    public GroupIsFullException(String message) {
        super(message);
    }

    public GroupIsFullException(Throwable cause) {
        super(cause);
    }

    public GroupIsFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
