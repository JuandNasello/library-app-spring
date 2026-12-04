package com.juand.libraryApp.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.juand.libraryApp.dto.BookDto;
import com.juand.libraryApp.dto.LoanDto;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;

class LoanDtoTest {

    @Test
    void testLoanDtoDefaultConstructor() {
        LoanDto loanDto = new LoanDto();
        assertEquals(0, loanDto.getId());
        assertEquals(0, loanDto.getUserId());
        assertEquals(null, loanDto.getUserName());
        assertEquals(null, loanDto.getBook());
    }

    @Test
    void testLoanDtoConstructor() {
        BookDto bookDto = new BookDto(1, "Book Title", "Author Name", 2020);
        LoanDto loanDto = new LoanDto(1, 2, "User Name", bookDto);

        assertEquals(1, loanDto.getId());
        assertEquals(2, loanDto.getUserId());
        assertEquals("User Name", loanDto.getUserName());
        assertEquals(bookDto, loanDto.getBook());
    }

    @Test
    void testLoanDtoGettersAndSetters() {
        LoanDto loanDto = new LoanDto();
        loanDto.setId(1);
        loanDto.setUserId(2);
        loanDto.setUserName("User Name");
        BookDto bookDto = new BookDto(1, "Book Title", "Author Name", 2020);
        loanDto.setBook(bookDto);

        assertEquals(1, loanDto.getId());
        assertEquals(2, loanDto.getUserId());
        assertEquals("User Name", loanDto.getUserName());
        assertEquals(bookDto, loanDto.getBook());
    }

    @Test
    void shouldCreateDtoFromEntity() {
        User user = new User(3, "Juan");
        Book book = new Book(5, "Rayuela", "Julio Cortázar", 1963);

        LoanDto result = LoanDto.fromEntity(new Loan(7, user, book));

        assertEquals(7, result.getId());
        assertEquals(3, result.getUserId());
        assertEquals("Juan", result.getUserName());
        assertEquals(5, result.getBook().getId());
    }

    @Test
    void shouldCreateEntityFromDto() {
        User user = new User(3, "Juan");
        LoanDto loanDto = new LoanDto(
                7, 3, "Juan", new BookDto(5, "Rayuela", "Julio Cortázar", 1963));

        Loan result = loanDto.toEntity(user);

        assertEquals(7, result.getId());
        assertEquals(user, result.getUser());
        assertEquals(5, result.getBook().getId());
    }
}