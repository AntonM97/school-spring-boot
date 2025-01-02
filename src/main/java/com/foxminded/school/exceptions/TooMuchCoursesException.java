package com.foxminded.school.exceptions;

import java.io.IOException;

public class TooMuchCoursesException extends IOException{

    private static final long serialVersionUID = -6060302833945655972L;

    public TooMuchCoursesException() {}

    public TooMuchCoursesException(String message) {
        super(message);
    }
    
 // Добавить также конструкторы для цепочек исключений —
 // см. далее раздел 5.1.7
    
    

}
