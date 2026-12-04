package com.juand.libraryApp.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.juand.libraryApp.exception.custom.BookAlreadyLoanedException;
import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.repository.LoanRepository;
import com.juand.libraryApp.repository.UserRepository;
import com.juand.libraryApp.service.LoanService;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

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
    void shouldAddBookToLoanQueue() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        assertDoesNotThrow(() -> loanService.addBookToLoanQueue(1));
    }

    @Test
    void shouldThrowWhenAddingUnknownBookToQueue() {
        when(bookRepository.findById(99)).thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(BookNotFoundException.class,
                () -> loanService.addBookToLoanQueue(99));

        assertEquals("El libro con ID 99 no se encuentra en la biblioteca.", exception.getMessage());
    }

    @Test
    void shouldNotAddLoanedBookToLoanQueue() {
        Loan existingLoan = new Loan(1, new User(1, "Ana"), book);
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.of(existingLoan));

        BookAlreadyLoanedException exception = assertThrows(BookAlreadyLoanedException.class,
                () -> loanService.addBookToLoanQueue(1));

        assertAll(
                () -> assertEquals("El libro con ID 1 ya se encuentra prestado.", exception.getMessage()),
                () -> assertThrows(BookNotFoundException.class, () -> loanService.getLoanQueue())
        );
    }

    @Test
    void shouldReturnLoanQueue() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        loanService.addBookToLoanQueue(1);
        List<Book> loans = loanService.getLoanQueue();
        assertEquals(1, loans.size());
    }

    @Test
    void shouldOrderLoanQueueByYearDescending() {
        Book newerBook = new Book(2, "Clean Code", "Robert C. Martin", 2008);
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(bookRepository.findById(2)).thenReturn(Optional.of(newerBook));

        loanService.addBookToLoanQueue(1);
        loanService.addBookToLoanQueue(2);

        List<Book> loans = loanService.getLoanQueue();

        assertAll(
                () -> assertEquals(newerBook, loans.get(0)),
                () -> assertEquals(book, loans.get(1)),
                () -> assertEquals(newerBook, loanService.getNextBookInLoanQueue())
        );
    }

    @Test
    void shouldNotDuplicateSameBookInLoanQueue() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));

        loanService.addBookToLoanQueue(1);
        loanService.addBookToLoanQueue(1);

        assertEquals(1, loanService.getLoanQueue().size());
    }

    @Test
    void shouldReturnNextBookInLoanQueue() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        loanService.addBookToLoanQueue(1);
        Book nextBook = loanService.getNextBookInLoanQueue();
        assertEquals(book, nextBook);
    }

    @Test
    void shouldTakeBookFromLoanQueue() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        loanService.addBookToLoanQueue(1);

        Book takenBook = loanService.takeNextBookInLoanQueue();
        assertEquals(book, takenBook);

        Exception exception = assertThrows(BookNotFoundException.class,
                () -> loanService.getNextBookInLoanQueue());
        assertEquals("No hay libros en la cola de préstamos.", exception.getMessage());
    }

    @Test
    void shouldThrowWhenTakingFromEmptyQueue() {
        BookNotFoundException exception = assertThrows(BookNotFoundException.class,
                () -> loanService.takeNextBookInLoanQueue());

        assertEquals("No hay libros en la cola de préstamos.", exception.getMessage());
    }

    @Test
    void shouldLoanNextBookToUser() {
        User user = new User(1, "Juan");
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(userRepository.findByUserName("Juan")).thenReturn(Optional.of(user));
        loanService.addBookToLoanQueue(1);
        Book loanedBook = loanService.loanNextBookToUser("Juan");
        assertEquals(book, loanedBook);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void shouldRejectNullUserName() {
        assertThrows(IllegalArgumentException.class, () -> loanService.loanNextBookToUser(null));
    }

    @Test
    void shouldRejectBlankUserName() {
        assertThrows(IllegalArgumentException.class, () -> loanService.loanNextBookToUser("   "));
    }

    @Test
    void shouldCreateUnknownUserWhenLoaningBook() {
        User savedUser = new User(1, "Ana");
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(userRepository.findByUserName("Ana")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        loanService.addBookToLoanQueue(1);

        Book loanedBook = loanService.loanNextBookToUser("  Ana  ");

        assertEquals(book, loanedBook);
        verify(userRepository).save(any(User.class));
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void shouldNotLoanABookThatIsAlreadyLoaned() {
        Loan existingLoan = new Loan(1, new User(1, "Ana"), book);
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.empty(), Optional.of(existingLoan));
        loanService.addBookToLoanQueue(1);

        BookAlreadyLoanedException exception = assertThrows(BookAlreadyLoanedException.class,
                () -> loanService.loanNextBookToUser("Juan"));

        assertAll(
                () -> assertEquals("El libro con ID 1 ya se encuentra prestado.", exception.getMessage()),
                () -> assertTrue(loanService.getLoanQueue().contains(book))
        );
    }

    @Test
    void shouldReturnLoanedBook() {
        Loan loan = new Loan(1, new User(1, "Juan"), book);
        when(loanRepository.findAll()).thenReturn(Arrays.asList(loan));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.of(loan));

        Book returnedBook = loanService.returnLoanedBook(1);

        assertAll(
                () -> assertEquals(book, returnedBook),
                () -> assertTrue(loanService.getLoanQueue().contains(book))
        );
        verify(loanRepository).delete(loan);
    }

    @Test
    void shouldThrowWhenPersistedLoanDisappearsDuringReturn() {
        Loan loan = new Loan(1, new User(1, "Juan"), book);
        when(loanRepository.findAll()).thenReturn(Arrays.asList(loan));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(BookNotFoundException.class,
                () -> loanService.returnLoanedBook(1));

        assertEquals("El libro con ID 1 no se encuentra prestado.", exception.getMessage());
    }

    @Test
    void shouldThrowWhenReturningBookThatIsNotLoaned() {
        Loan loan = new Loan(1, new User(1, "Juan"), book);
        when(loanRepository.findAll()).thenReturn(Arrays.asList(loan));

        BookNotFoundException exception = assertThrows(BookNotFoundException.class,
                () -> loanService.returnLoanedBook(99));

        assertEquals("El libro con ID 99 no se encuentra prestado.", exception.getMessage());
    }

    @Test
    void shouldKeepUserEntryWhenReturningOneOfMultipleBooks() {
        User user = new User(1, "Juan");
        Book secondBook = new Book(2, "Clean Code", "Robert C. Martin", 2008);
        Loan firstLoan = new Loan(1, user, book);
        Loan secondLoan = new Loan(2, user, secondBook);
        when(loanRepository.findAll()).thenReturn(Arrays.asList(firstLoan, secondLoan));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.of(firstLoan));

        loanService.returnLoanedBook(1);

        assertAll(
                () -> assertTrue(loanService.getLoanedBooksByUser().containsKey("Juan")),
                () -> assertEquals(Arrays.asList(secondBook), loanService.getLoanedBooksByUser().get("Juan"))
        );
    }

    @Test
    void shouldNotDuplicateBookInLoanQueueWhenReturningIt() {
        Loan loan = new Loan(1, new User(1, "Juan"), book);
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(loanRepository.findAll()).thenReturn(Arrays.asList(loan));
        when(loanRepository.findByBookId(1)).thenReturn(Optional.empty(), Optional.of(loan));
        loanService.addBookToLoanQueue(1);

        loanService.returnLoanedBook(1);

        assertEquals(1, loanService.getLoanQueue().size());
    }

    @Test
    void shouldGetLoanedBooksByUser() {
        Loan loan = new Loan(1, new User(1, "Juan"), book);
        when(loanRepository.findAll()).thenReturn(Arrays.asList(loan));

        assertAll(
                () -> assertEquals(1, loanService.getLoanedBooksByUser().size()),
                () -> assertTrue(loanService.getLoanedBooksByUser().containsKey("Juan")),
                () -> assertTrue(loanService.getLoanedBooksByUser().get("Juan").contains(book))
        );
    }

    @Test
    void shouldThrowWhenThereAreNoLoanedBooks() {
        when(loanRepository.findAll()).thenReturn(Arrays.asList());

        BookNotFoundException exception = assertThrows(BookNotFoundException.class,
                () -> loanService.getLoanedBooksByUser());

        assertEquals("No hay libros prestados a ningún usuario.", exception.getMessage());
    }
}