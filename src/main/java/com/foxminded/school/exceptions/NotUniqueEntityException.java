package com.foxminded.school.exceptions;

public class NotUniqueEntityException extends ServiceException {

    private static final long serialVersionUID = 2081612078167241536L;

    public NotUniqueEntityException() {
        super();
    }

    public NotUniqueEntityException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotUniqueEntityException(String message) {
        super(message);
    }

    public NotUniqueEntityException(Throwable cause) {
        super(cause);
    }
}
