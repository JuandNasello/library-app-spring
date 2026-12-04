package com.juand.libraryApp.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.juand.libraryApp.model.Book;

public class BookTest {

	@Test
	void defaultConstructorAndSettersShouldAssignValues() {
		Book book = new Book();

		book.setId(1);
		book.setTitle("Clean Code");
		book.setAuthor("Robert C. Martin");
		book.setYear(2008);

		assertEquals(1, book.getId());
		assertEquals("Clean Code", book.getTitle());
		assertEquals("Robert C. Martin", book.getAuthor());
		assertEquals(2008, book.getYear());
	}

	@Test
	void parameterizedConstructorAndGettersShouldReturnProvidedValues() {
		Book book = new Book(2, "Effective Java", "Joshua Bloch", 2018);

		assertEquals(2, book.getId());
		assertEquals("Effective Java", book.getTitle());
		assertEquals("Joshua Bloch", book.getAuthor());
		assertEquals(2018, book.getYear());
	}

	@Test
	void toStringShouldIncludeAllBookFields() {
		Book book = new Book(3, "Dune", "Frank Herbert", 1965);

		assertEquals("Libro [ID=3, título=Dune, autor=Frank Herbert, año=1965]", book.toString());
	}

	@Test
	void equalsShouldUseIdOnlyAndHandleInvalidComparisons() {
		Book book = new Book(4, "The Hobbit", "J. R. R. Tolkien", 1937);
		Book sameId = new Book(4, "Other title", "Other author", 2024);
		Book differentId = new Book(5, "The Hobbit", "J. R. R. Tolkien", 1937);

		assertTrue(book.equals(book));
		assertEquals(book, sameId);
		assertEquals(sameId, book);
		assertNotEquals(book, differentId);
		assertFalse(book.equals(null));
		assertFalse(book.equals("not a book"));
	}

	@Test
	void hashCodeShouldMatchForBooksWithSameId() {
		Book book = new Book(6, "1984", "George Orwell", 1949);
		Book sameId = new Book(6, "Animal Farm", "George Orwell", 1945);
		Book differentId = new Book(7, "1984", "George Orwell", 1949);

		assertEquals(book.hashCode(), sameId.hashCode());
		assertNotEquals(book.hashCode(), differentId.hashCode());
	}

	@Test
	void compareToShouldOrderBooksByTitleIgnoringCase() {
		Book cleanCode = new Book(8, "clean code", "Robert C. Martin", 2008);
		Book effectiveJava = new Book(9, "Effective Java", "Joshua Bloch", 2018);
		Book sameTitle = new Book(10, "CLEAN CODE", "Other author", 2020);

		assertAll(
			() -> assertTrue(cleanCode.compareTo(effectiveJava) < 0),
			() -> assertTrue(effectiveJava.compareTo(cleanCode) > 0),
			() -> assertEquals(0, cleanCode.compareTo(sameTitle))
		);
	}
}
