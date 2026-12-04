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
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.User;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.repository.LoanRepository;
import com.juand.libraryApp.repository.UserRepository;
import com.juand.libraryApp.service.LoanService;

@ExtendWith(MockitoExtension.class)
class LoanServiceExceptionTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanService loanService;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book(1, "Cálculo de una variable", "James Stewart", 1987);
    }

    @Test
    void shouldReturnEmptyLoanQueue() {
        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            loanService.getLoanQueue();
        });

        assertEquals("No hay libros en la cola de préstamos.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenLoaningBookWithEmptyQueue() {
        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            loanService.loanNextBookToUser("Juan");
        });

        assertEquals("No hay libros en la cola de préstamos.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankUsernameWhenLoaningBook() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        loanService.addBookToLoanQueue(1);
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> loanService.loanNextBookToUser("   "));
        assertEquals("El nombre del usuario no puede estar vacío.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenReturningBookByIdIsNotLoaned() {
        Book anotherBook = new Book(2, "Algebra de Baldor", "Aurelio Baldor", 1980);
        when(bookRepository.findById(2)).thenReturn(Optional.of(anotherBook));
        when(userRepository.findByUserName("Juan")).thenReturn(Optional.of(new User(1, "Juan")));

        loanService.addBookToLoanQueue(2);
        loanService.loanNextBookToUser("Juan");

        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            loanService.returnLoanedBook(1);
        });

        assertEquals("El libro con ID 1 no se encuentra prestado.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenLoanedBooksByUserHashMapIsEmpty() {
        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            loanService.getLoanedBooksByUser();
        });

        assertEquals("No hay libros prestados a ningún usuario.", exception.getMessage());
    }
}