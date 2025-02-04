package com.foxminded.school.exceptions;

public class ServiceException extends RuntimeException {

    private static final long serialVersionUID = -2830289234920558517L;

    public ServiceException() {
    }

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(Throwable cause) {
        initCause(cause);
    }

    public ServiceException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }

}
