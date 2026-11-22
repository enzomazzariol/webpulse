package com.enzomazzariol.webpulse.exceptions;

public class InvalidUrlException extends RuntimeException {
    public InvalidUrlException(String message){
        super(message);
    }
}
