package com.juand.libraryApp.service;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Arrays;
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
class BookServiceTest {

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
	void shouldReturnAllBooks() {
		List<Book> books = Arrays.asList(book);
		when(bookRepository.findAll()).thenReturn(books);

		List<Book> result = bookService.getAllBooks();
		assertEquals(1, result.size());
	}

	@Test
	void shouldThrowWhenNoBooksAreAvailable() {
		when(bookRepository.findAll()).thenReturn(Arrays.asList());

		BookNotFoundException exception = assertThrows(BookNotFoundException.class,
			() -> bookService.getAllBooks());

		assertEquals("No hay libros disponibles.", exception.getMessage());
	}

	@Test
	void shouldReturnBookByTitle() {
		when(bookRepository.findByTitleIgnoreCase("Cálculo de una variable")).thenReturn(book);

		Book result = bookService.getBookByTitle("Cálculo de una variable");
		assertEquals("Cálculo de una variable", result.getTitle());
	}

	@Test
	void shouldThrowWhenBookTitleDoesNotExist() {
		when(bookRepository.findByTitleIgnoreCase("Desconocido")).thenReturn(null);

		BookNotFoundException exception = assertThrows(BookNotFoundException.class,
			() -> bookService.getBookByTitle("Desconocido"));

		assertEquals("El libro Desconocido no se encuentra en la biblioteca.", exception.getMessage());
	}

	@Test
	void shouldReturnBookById() {
		when(bookRepository.findById(1)).thenReturn(Optional.of(book));

		Book result = bookService.getBookById(1);
		assertEquals(1, result.getId());
	}

	@Test
	void shouldThrowWhenBookIdDoesNotExist() {
		when(bookRepository.findById(99)).thenReturn(Optional.empty());

		BookNotFoundException exception = assertThrows(BookNotFoundException.class,
			() -> bookService.getBookById(99));

		assertEquals("El libro con ID 99 no se encuentra en la biblioteca.", exception.getMessage());
	}

	@Test
	void shouldReturnAuthors() {
		List<Book> books = Arrays.asList(book);
		when(bookRepository.findAll()).thenReturn(books);
		Set<String> authors = bookService.getAuthors();

		assertAll(
			() -> assertEquals(1, authors.size()),
			() -> assertTrue(authors.contains("James Stewart"))
		);
	}

	@Test
	void shouldCreateBook() {
		when(bookRepository.save(book)).thenReturn(book);

		Book result = bookService.createBook(book);
		assertEquals("Cálculo de una variable", result.getTitle());
	}

	@Test
	void shouldRejectBookWithNullTitle() {
		book.setTitle(null);

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithBlankTitle() {
		book.setTitle("   ");

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithNullAuthor() {
		book.setAuthor(null);

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithBlankAuthor() {
		book.setAuthor("   ");

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithNullYear() {
		book.setYear(null);

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithNonPositiveYear() {
		book.setYear(0);

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldRejectBookWithFutureYear() {
		book.setYear(2027);

		assertThrows(InvalidBookException.class, () -> bookService.createBook(book));
	}

	@Test
	void shouldUpdateBook() {
		when(bookRepository.existsById(book.getId())).thenReturn(true);
		when(bookRepository.save(book)).thenReturn(book);

		Book result = bookService.updateBook(book);
		assertEquals(book, result);
	}

	@Test
	void shouldThrowWhenUpdatingNonExistingBook() {
		when(bookRepository.existsById(book.getId())).thenReturn(false);

		assertThrows(BookNotFoundException.class, () -> bookService.updateBook(book));
	}

	@Test
	void shouldRejectBlankTitleWhenUpdatingBook() {
		book.setTitle("   ");
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		assertThrows(InvalidBookException.class, () -> bookService.updateBook(book));
	}

	@Test
	void shouldRejectBlankAuthorWhenUpdatingBook() {
		book.setAuthor("   ");
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		assertThrows(InvalidBookException.class, () -> bookService.updateBook(book));
	}

	@Test
	void shouldRejectNonPositiveYearWhenUpdatingBook() {
		book.setYear(0);
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		assertThrows(InvalidBookException.class, () -> bookService.updateBook(book));
	}

	@Test
	void shouldRejectFutureYearWhenUpdatingBook() {
		book.setYear(2027);
		when(bookRepository.existsById(book.getId())).thenReturn(true);

		assertThrows(InvalidBookException.class, () -> bookService.updateBook(book));
	}

	@Test
	void shouldAllowNullFieldsWhenPartiallyUpdatingBook() {
		Book partialBook = new Book(1, null, null, null);
		when(bookRepository.existsById(partialBook.getId())).thenReturn(true);
		when(bookRepository.save(partialBook)).thenReturn(partialBook);

		Book result = bookService.updateBook(partialBook);

		assertEquals(partialBook, result);
	}

	@Test
	void shouldDeleteBookByTitle() {
		when(bookRepository.findByTitleIgnoreCase("Cálculo de una variable")).thenReturn(book);
		assertDoesNotThrow(() -> bookService.deleteBookByTitle("Cálculo de una variable"));
	}

	@Test
	void shouldThrowWhenDeletingUnknownTitle() {
		when(bookRepository.findByTitleIgnoreCase("Desconocido")).thenReturn(null);

		assertThrows(BookNotFoundException.class,
			() -> bookService.deleteBookByTitle("Desconocido"));
	}

	@Test
	void shouldDeleteBookById() {
		when(bookRepository.findById(1)).thenReturn(Optional.of(book));
		assertDoesNotThrow(() -> bookService.deleteBookById(1));
	}

	@Test
	void shouldThrowWhenDeletingUnknownId() {
		when(bookRepository.findById(99)).thenReturn(Optional.empty());

		assertThrows(BookNotFoundException.class, () -> bookService.deleteBookById(99));
	}

}