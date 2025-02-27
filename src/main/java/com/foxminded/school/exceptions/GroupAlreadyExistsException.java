package com.foxminded.school.exceptions;

public class GroupAlreadyExistsException extends ServiceException{

    private static final long serialVersionUID = 6353185416670521199L;

    public GroupAlreadyExistsException() {
        super();
    }

    public GroupAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public GroupAlreadyExistsException(String message) {
        super(message);
    }

    public GroupAlreadyExistsException(Throwable cause) {
        super(cause);
    }
    
    

}
