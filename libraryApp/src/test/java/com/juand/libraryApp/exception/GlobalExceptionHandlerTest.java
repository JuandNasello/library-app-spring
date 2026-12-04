package com.juand.libraryApp.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.juand.libraryApp.exception.GlobalExceptionHandler;
import com.juand.libraryApp.exception.custom.BookAlreadyLoanedException;
import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.exception.custom.InvalidBookException;

public class GlobalExceptionHandlerTest {

	private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

	@Test
	void handleBookNotFoundExceptionReturnsNotFoundAndMessage() {
		String message = "Book not found";

		ResponseEntity<String> response = exceptionHandler
				.handleBookNotFoundException(new BookNotFoundException(message));

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals(message, response.getBody());
	}

	@Test
	void handleBookAlreadyLoanedExceptionReturnsConflictAndMessage() {
		String message = "Book already loaned";

		ResponseEntity<String> response = exceptionHandler
				.handleBookAlreadyLoanedException(new BookAlreadyLoanedException(message));

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertEquals(message, response.getBody());
	}

	@Test
	void handleInvalidBookExceptionReturnsBadRequestAndMessage() {
		String message = "Invalid book";

		ResponseEntity<String> response = exceptionHandler
				.handleInvalidBookException(new InvalidBookException(message));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(message, response.getBody());
	}
}
