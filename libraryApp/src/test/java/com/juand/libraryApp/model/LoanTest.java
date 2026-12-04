package com.juand.libraryApp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;

public class LoanTest {

    @Test
    void defaultConstructorAndSettersShouldAssignValues() {
        User user = new User(1, "Juan");
        Book book = new Book(1, "Clean Code", "Robert C. Martin", 2008);
        Loan loan = new Loan();

        loan.setId(1);
        loan.setUser(user);
        loan.setBook(book);

        assertEquals(1, loan.getId());
        assertSame(user, loan.getUser());
        assertSame(book, loan.getBook());
    }

    @Test
    void parameterizedConstructorAndGettersShouldReturnProvidedValues() {
        User user = new User(2, "Ana");
        Book book = new Book(2, "Effective Java", "Joshua Bloch", 2018);

        Loan loan = new Loan(2, user, book);

        assertEquals(2, loan.getId());
        assertSame(user, loan.getUser());
        assertSame(book, loan.getBook());
    }
}