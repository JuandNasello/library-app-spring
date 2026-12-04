package com.juand.libraryApp.exception.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.exception.custom.InvalidBookException;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.service.BookService;

@ExtendWith(MockitoExtension.class)
class BookServiceExceptionTest {

	@Mock
	private BookRepository bookRepository;

	@InjectMocks
	private BookService bookService;

	private Book book;

	@BeforeEach
	void setUp() {
		book = new Book(1, "Cálculo de una variable", "James Stewart", 1987);
	}

	@Test
	void shouldThrowExceptionWhenBookNotFoundByTitle() {
		when(bookRepository.findByTitleIgnoreCase("Nonexistent Book")).thenReturn(null);

		Exception exception = assertThrows(BookNotFoundException.class, () -> {
			bookService.deleteBookByTitle("Nonexistent Book");
		});

		assertEquals("El libro Nonexistent Book no se encuentra en la biblioteca.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenBookNotFoundById() {
		when(bookRepository.findById(999)).thenReturn(Optional.empty());

		Exception exception = assertThrows(BookNotFoundException.class, () -> {
			bookService.deleteBookById(999);
		});

		assertEquals("El libro con ID 999 no se encuentra en la biblioteca.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenUpdatingNonexistentBook() {
		when(bookRepository.existsById(book.getId())).thenReturn(false);

		Exception exception = assertThrows(BookNotFoundException.class, () -> {
			bookService.updateBook(book);
		});

		assertEquals("El libro con ID 1 no se encuentra en la biblioteca.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenUpdatingBookWithEmptyTitle() {
		book.setTitle("   ");
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.updateBook(book);
		});

		assertEquals("El título del libro no puede estar vacío.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenUpdatingBookWithEmptyAuthor() {
		book.setAuthor("   ");
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.updateBook(book);
		});

		assertEquals("El autor del libro no puede estar vacío.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenUpdatingBookWithInvalidYear() {
		book.setYear(-1987);
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.updateBook(book);
		});

		assertEquals("El año de publicación del libro debe ser un número positivo.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenUpdatingBookWithFutureYear() {
		book.setYear(2027);
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.updateBook(book);
		});

		assertEquals("El año de publicación del libro no puede ser mayor a 2026.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenCreatingBookWithEmptyTitle() {
		book.setTitle("   ");

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.createBook(book);
		});

		assertEquals("El título del libro no puede estar vacío.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenCreatingBookWithEmptyAuthor() {
		book.setAuthor("   ");

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.createBook(book);
		});

		assertEquals("El autor del libro no puede estar vacío.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenCreatingBookWithInvalidYear() {
		book.setYear(-1987);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.createBook(book);
		});

		assertEquals("El año de publicación del libro debe ser un número positivo.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenCreatingBookWithFutureYear() {
		book.setYear(2027);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.createBook(book);
		});

		assertEquals("El año de publicación del libro no puede ser mayor a 2026.", exception.getMessage());
	}

	@Test
	void shouldThrowExceptionWhenCreatingBookWithNullYear() {
		book.setYear(null);

		Exception exception = assertThrows(InvalidBookException.class, () -> {
			bookService.createBook(book);
		});

		assertEquals("El año de publicación del libro no puede ser nulo.", exception.getMessage());
	}

}