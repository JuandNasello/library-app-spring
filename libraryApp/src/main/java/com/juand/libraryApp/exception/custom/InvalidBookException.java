package com.juand.libraryApp.exception.custom;

public class InvalidBookException extends RuntimeException {
    public InvalidBookException(String message) {
        super(message);
    }

}
