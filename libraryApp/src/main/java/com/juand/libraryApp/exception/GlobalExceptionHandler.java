package com.juand.libraryApp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.juand.libraryApp.exception.custom.BookAlreadyLoanedException;
import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.exception.custom.InvalidBookException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<String> handleBookNotFoundException(BookNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(BookAlreadyLoanedException.class)
    public ResponseEntity<String> handleBookAlreadyLoanedException(BookAlreadyLoanedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
    
    @ExceptionHandler(InvalidBookException.class)
    public ResponseEntity<String> handleInvalidBookException(InvalidBookException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
