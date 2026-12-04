package com.juand.libraryApp.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.juand.libraryApp.config.SecurityConfig;
import com.juand.libraryApp.controller.LoanController;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.service.LoanService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@Import(SecurityConfig.class)
public class LoanControllerTest {

    private static final String BASIC_AUTHORIZATION = "Basic YWRtaW46MTIzNA==";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
	private LoanService loanService;

    @Test
    void shouldReturnLoanQueue() throws Exception {
	when(loanService.getLoanQueue()).thenReturn(Arrays.asList(
		new Book(1, "Cálculo de una variable", "James Stewart", 1987),
		new Book(2, "El Quijote", "Miguel de Cervantes", 1605)
	));

	mockMvc.perform(get("/api/books/loan-queue")
		.header("Authorization", BASIC_AUTHORIZATION)
		.accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$[0].id").value(1))
		.andExpect(jsonPath("$[0].title").value("Cálculo de una variable"))
		.andExpect(jsonPath("$[1].id").value(2))
		.andExpect(jsonPath("$[1].title").value("El Quijote"));
    }

    @Test
    void shouldReturnNextBookInLoanQueue() throws Exception {
	when(loanService.getNextBookInLoanQueue())
		.thenReturn(new Book(1, "Cálculo de una variable", "James Stewart", 1987));

	mockMvc.perform(get("/api/books/loan-queue/next")
		.header("Authorization", BASIC_AUTHORIZATION)
		.accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(1))
		.andExpect(jsonPath("$.title").value("Cálculo de una variable"))
		.andExpect(jsonPath("$.author").value("James Stewart"))
		.andExpect(jsonPath("$.year").value(1987));
    }

    @Test
    void shouldReturnLoanedBooksByUser() throws Exception {
	List<Book> books = Arrays.asList(
		new Book(2, "El Quijote", "Miguel de Cervantes", 1605)
	);
	Map<String, List<Book>> loans = new HashMap<>();
	loans.put("juan", books);
	when(loanService.getLoanedBooksByUser()).thenReturn(loans);

	mockMvc.perform(get("/api/books/loans")
		.header("Authorization", BASIC_AUTHORIZATION)
		.accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.juan[0].id").value(2))
		.andExpect(jsonPath("$.juan[0].title").value("El Quijote"))
		.andExpect(jsonPath("$.juan[0].author").value("Miguel de Cervantes"));
    }

    @Test
    void shouldRejectUnauthenticatedGetRequests() throws Exception {
	mockMvc.perform(get("/api/books/loan-queue"))
		.andExpect(status().isUnauthorized());

	verifyNoInteractions(loanService);
    }

    @Test
    void shouldAddBookToLoanQueue() throws Exception {
	Book book = new Book(3, "Rayuela", "Julio Cortázar", 1963);
	when(loanService.addBookToLoanQueue(3)).thenReturn(book);

	mockMvc.perform(post("/api/books/loan-queue/{id}", 3)
		.header("Authorization", BASIC_AUTHORIZATION)
		.accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isCreated())
		.andExpect(header().string("Location", "http://localhost/api/books/loan-queue/3"))
		.andExpect(jsonPath("$.id").value(3))
		.andExpect(jsonPath("$.title").value("Rayuela"))
		.andExpect(jsonPath("$.author").value("Julio Cortázar"))
		.andExpect(jsonPath("$.year").value(1963));

	verify(loanService).addBookToLoanQueue(3);
    }

    @Test
    void shouldLoanNextBookToUser() throws Exception {
	Book book = new Book(2, "El Quijote", "Miguel de Cervantes", 1605);
	when(loanService.loanNextBookToUser("juan")).thenReturn(book);

	mockMvc.perform(post("/api/books/loans/{userName}", "juan")
		.header("Authorization", BASIC_AUTHORIZATION)
		.accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isCreated())
		.andExpect(header().string("Location", "http://localhost/api/books/loans/juan"))
		.andExpect(jsonPath("$.id").value(2))
		.andExpect(jsonPath("$.title").value("El Quijote"))
		.andExpect(jsonPath("$.author").value("Miguel de Cervantes"))
		.andExpect(jsonPath("$.year").value(1605));

	verify(loanService).loanNextBookToUser("juan");
    }

    @Test
    void shouldRejectUnauthenticatedPostRequests() throws Exception {
	mockMvc.perform(post("/api/books/loan-queue/{id}", 3))
		.andExpect(status().isUnauthorized());

	mockMvc.perform(post("/api/books/loans/{userName}", "juan"))
		.andExpect(status().isUnauthorized());

	verifyNoInteractions(loanService);
    }

    @Test
    void shouldReturnLoanedBook() throws Exception {
        Book book = new Book(2, "El Quijote", "Miguel de Cervantes", 1605);
		when(loanService.returnLoanedBook(2)).thenReturn(book);

        mockMvc.perform(delete("/api/books/loans/{id}", 2)
        .header("Authorization", BASIC_AUTHORIZATION)
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.title").value("El Quijote"))
        .andExpect(jsonPath("$.author").value("Miguel de Cervantes"))
        .andExpect(jsonPath("$.year").value(1605));

		verify(loanService).returnLoanedBook(2);
    }

    @Test
    void shouldRejectUnauthenticatedDeleteRequests() throws Exception {
        mockMvc.perform(delete("/api/books/loans/{id}", 2))
        .andExpect(status().isUnauthorized());

		verifyNoInteractions(loanService);
    }
}
