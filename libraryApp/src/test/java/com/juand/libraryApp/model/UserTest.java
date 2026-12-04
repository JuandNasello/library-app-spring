package com.juand.libraryApp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;

public class UserTest {

    @Test
    void defaultConstructorShouldInitializeEmptyLoansList() {
        User user = new User();

        assertNotNull(user.getLoans());
        assertTrue(user.getLoans().isEmpty());
    }

    @Test
    void defaultConstructorAndSettersShouldAssignValues() {
        User user = new User();
        List<Loan> loans = new ArrayList<>();

        user.setId(1);
        user.setUserName("Juan");
        user.setLoans(loans);

        assertEquals(1, user.getId());
        assertEquals("Juan", user.getUserName());
        assertSame(loans, user.getLoans());
    }

    @Test
    void parameterizedConstructorAndGettersShouldReturnProvidedValues() {
        User user = new User(2, "Ana");

        assertEquals(2, user.getId());
        assertEquals("Ana", user.getUserName());
        assertNotNull(user.getLoans());
        assertTrue(user.getLoans().isEmpty());
    }
}