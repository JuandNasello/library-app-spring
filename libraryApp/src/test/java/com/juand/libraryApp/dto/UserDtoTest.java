package com.juand.libraryApp.dto;

import org.junit.jupiter.api.Test;

import com.juand.libraryApp.dto.BookDto;
import com.juand.libraryApp.dto.LoanDto;
import com.juand.libraryApp.dto.UserDto;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

public class UserDtoTest {

    @Test
    void testUserDtoDefaultConstructor() {
        UserDto userDto = new UserDto();
        assertNotNull(userDto);
        assertEquals(0, userDto.getId());
        assertNull(userDto.getUserName());
        assertNull(userDto.getLoans());
    }

    @Test
    void testUserDtoConstructor() {
        UserDto userDto = new UserDto(1, "testUser", null);
        assertEquals(1, userDto.getId());
        assertEquals("testUser", userDto.getUserName());
        assertNull(userDto.getLoans());
    }

    @Test
    public void testUserDtoGettersAndSetters() {
        UserDto userDto = new UserDto();
        userDto.setId(1);
        userDto.setUserName("testUser");
        userDto.setLoans(Arrays.asList(new LoanDto(1, 1, "testUser", new BookDto(1, "Book 1", "Author 1", 2000))));

        assertEquals(1, userDto.getId());
        assertEquals("testUser", userDto.getUserName());
        assertEquals(1, userDto.getLoans().size());
    }

    @Test
    public void testFromEntity() {
        User user = new User(1, "testUser");

        Loan loan1 = new Loan(1, user, new Book(1, "Book 1", "Author 1", 2000));
        Loan loan2 = new Loan(2, user, new Book(2, "Book 2", "Author 2", 2001));

        user.setLoans(Arrays.asList(loan1, loan2));

        UserDto userDto = UserDto.fromEntity(user);

        assertEquals(user.getId(), userDto.getId());
        assertEquals(user.getUserName(), userDto.getUserName());
        assertEquals(user.getLoans().size(), userDto.getLoans().size());
    }

    @Test
    public void testToEntity() {
        BookDto book = new BookDto(1, "Book 1", "Author 1", 2000);
        LoanDto loan = new LoanDto(1, 1, "testUser", book);

        UserDto userDto = new UserDto(1, "testUser", Arrays.asList(loan));

        User user = userDto.toEntity();

        assertEquals(userDto.getId(), user.getId());
        assertEquals(userDto.getUserName(), user.getUserName());
        assertEquals(userDto.getLoans().size(), user.getLoans().size());
    }

    @Test
    void testToEntityWithNullLoans() {
        UserDto userDto = new UserDto(1, "testUser", null);

        User user = userDto.toEntity();

        assertAll(
                () -> assertEquals(userDto.getId(), user.getId()),
                () -> assertEquals(userDto.getUserName(), user.getUserName()),
                () -> assertTrue(user.getLoans().isEmpty())
        );
    }

}
