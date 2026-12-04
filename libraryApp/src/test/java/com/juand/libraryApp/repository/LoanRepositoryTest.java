package com.juand.libraryApp.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.repository.LoanRepository;
import com.juand.libraryApp.repository.UserRepository;

@DataJpaTest
class LoanRepositoryTest {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        loanRepository.deleteAll();
        userRepository.deleteAll();
        bookRepository.deleteAll();
    }

    @Test
    void shouldPersistLoanRelationships() {
        Book book = bookRepository.save(new Book(0, "Rayuela", "Julio Cortázar", 1963));
        User user = userRepository.save(new User(0, "Juan"));
        loanRepository.save(new Loan(0, user, book));
        entityManager.flush();
        entityManager.clear();

        Loan persistedLoan = loanRepository.findByBookId(book.getId()).orElseThrow(AssertionError::new);
        User persistedUser = userRepository.findById(user.getId()).orElseThrow(AssertionError::new);

        assertThat(persistedLoan.getBook().getTitle()).isEqualTo("Rayuela");
        assertThat(persistedLoan.getUser().getUserName()).isEqualTo("Juan");
        assertThat(persistedUser.getLoans()).hasSize(1);
        assertThat(persistedUser.getLoans().get(0).getBook().getId()).isEqualTo(book.getId());
    }
}