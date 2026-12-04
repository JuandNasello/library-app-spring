package com.juand.libraryApp.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.repository.BookRepository;

@DataJpaTest
public class BookRepositoryTest {

	@Autowired
	private BookRepository bookRepository;

	@BeforeEach
	void setUp() {
		bookRepository.deleteAll();
	}

	@Test
	void findByTitleIgnoreCaseReturnsBookWhenTitleDiffersOnlyByCase() {
		Book savedBook = bookRepository.save(new Book(0, "El Principito", "Antoine de Saint-Exupery", 1943));

		Book foundBook = bookRepository.findByTitleIgnoreCase("el principito");

		assertThat(foundBook).isNotNull();
		assertThat(foundBook.getId()).isEqualTo(savedBook.getId());
		assertThat(foundBook.getTitle()).isEqualTo("El Principito");
	}

	@Test
	void findByTitleIgnoreCaseReturnsNullWhenTitleDoesNotExist() {
		bookRepository.save(new Book(0, "Dune", "Frank Herbert", 1965));

		Book foundBook = bookRepository.findByTitleIgnoreCase("Fundacion");

		assertThat(foundBook).isNull();
	}
}
