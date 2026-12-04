package com.juand.libraryApp.service;

import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.exception.custom.BookAlreadyLoanedException;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.repository.LoanRepository;
import com.juand.libraryApp.repository.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final HashMap<String, List<Book>> loanedBooksByUser = new HashMap<>();
    private final Queue<Book> loanQueue = new PriorityQueue<>(new Comparator<Book>() {
        @Override
        public int compare(Book book1, Book book2) {
            return Integer.compare(book2.getYear(), book1.getYear());
        }
    });

    public LoanService(BookRepository bookRepository, UserRepository userRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
    }

    public Book addBookToLoanQueue(Integer id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("El libro con ID " + id + " no se encuentra en la biblioteca."));

        if (loanRepository.findByBookId(id).isPresent()) {
            throw new BookAlreadyLoanedException("El libro con ID " + id + " ya se encuentra prestado.");
        }

        addToLoanQueueIfAbsent(book);
        return book;
    }

    private void addToLoanQueueIfAbsent(Book book) {
        if (loanQueue.stream().noneMatch(queuedBook -> Objects.equals(queuedBook.getId(), book.getId()))) {
            loanQueue.offer(book);
        }
    }

    public List<Book> getLoanQueue() {
        List<Book> queuedBooks = new ArrayList<>(loanQueue);

        if (queuedBooks.isEmpty()) {
            throw new BookNotFoundException("No hay libros en la cola de préstamos.");
        }

        queuedBooks.sort(new Comparator<Book>() {
            @Override
            public int compare(Book book1, Book book2) {
                return Integer.compare(book2.getYear(), book1.getYear());
            }
        });
        return queuedBooks;
    }

    public Book getNextBookInLoanQueue() {
        Book book = loanQueue.peek();
        if (book == null) {
            throw new BookNotFoundException("No hay libros en la cola de préstamos.");
        }
        return book;
    }

    public Book takeNextBookInLoanQueue() {
        Book book = loanQueue.poll();
        if (book == null) {
            throw new BookNotFoundException("No hay libros en la cola de préstamos.");
        }
        return book;
    }

    @Transactional
    public Book loanNextBookToUser(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del usuario no puede estar vacío.");
        }

        Book book = takeNextBookInLoanQueue();
        if (loanRepository.findByBookId(book.getId()).isPresent()) {
            addToLoanQueueIfAbsent(book);
            throw new BookAlreadyLoanedException("El libro con ID " + book.getId() + " ya se encuentra prestado.");
        }
        String normalizedUserName = userName.trim();
        User user = userRepository.findByUserName(normalizedUserName)
                .orElseGet(() -> userRepository.save(new User(0, normalizedUserName)));
        loanRepository.save(new Loan(0, user, book));
        loanedBooksByUser.computeIfAbsent(normalizedUserName, key -> new ArrayList<>()).add(book);
        return book;
    }

    @Transactional
    public Book returnLoanedBook(Integer id) {
        loadPersistedLoansIfNecessary();
        Iterator<Map.Entry<String, List<Book>>> users = loanedBooksByUser.entrySet().iterator();

        while (users.hasNext()) {
            Map.Entry<String, List<Book>> entry = users.next();
            Iterator<Book> books = entry.getValue().iterator();

            while (books.hasNext()) {
                Book book = books.next();
                if (Objects.equals(book.getId(), id)) {
                    Loan loan = loanRepository.findByBookId(id)
                            .orElseThrow(() -> new BookNotFoundException(
                                    "El libro con ID " + id + " no se encuentra prestado."));
                    loanRepository.delete(loan);
                    books.remove();
                    if (entry.getValue().isEmpty()) {
                        users.remove();
                    }
                    addToLoanQueueIfAbsent(book);
                    return book;
                }
            }
        }
        throw new BookNotFoundException("El libro con ID " + id + " no se encuentra prestado.");
    }

    @Transactional(readOnly = true)
    public Map<String, List<Book>> getLoanedBooksByUser() {
        loadPersistedLoansIfNecessary();
        if (loanedBooksByUser.isEmpty()) {
            throw new BookNotFoundException("No hay libros prestados a ningún usuario.");
        }

        Map<String, List<Book>> loans = new HashMap<>();
        for (Map.Entry<String, List<Book>> entry : loanedBooksByUser.entrySet()) {
            loans.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return loans;
    }

    private void loadPersistedLoansIfNecessary() {
        if (!loanedBooksByUser.isEmpty()) {
            return;
        }

        for (Loan loan : loanRepository.findAll()) {
            String userName = loan.getUser().getUserName();
            loanedBooksByUser.computeIfAbsent(userName, key -> new ArrayList<>()).add(loan.getBook());
        }
    }
}