package com.foxminded.school.exceptions;

import java.io.IOException;

public class GroupIsFullException extends IOException{

    private static final long serialVersionUID = -3938951642045990240L;

    public GroupIsFullException() {}

    public GroupIsFullException(String message, Throwable cause) {
        super(message, cause);
    }

    public GroupIsFullException(String message) {
        super(message);
    }

    public GroupIsFullException(Throwable cause) {
        super(cause);
    }

    
 // Добавить также конструкторы для цепочек исключений —
 // см. далее раздел 5.1.7
}
