package com.juand.libraryApp.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.juand.libraryApp.config.SecurityConfig;
import com.juand.libraryApp.controller.BookController;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.service.BookService;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    void shouldReturnAllBooks() throws Exception {
        when(bookService.getAllBooks()).thenReturn(Arrays.asList(
                new Book(1, "Cálculo de una variable", "James Stewart", 1987),
                new Book(2, "El Quijote", "Miguel de Cervantes", 1605)
        ));

        mockMvc.perform(get("/api/books")
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Cálculo de una variable"))
        .andExpect(jsonPath("$[1].title").value("El Quijote"));
    }

    @Test
    void shouldReturnAllAuthors() throws Exception {
        Set<String> authors = new TreeSet<>(Arrays.asList(
                "James Stewart", "Miguel de Cervantes"
        ));
        when(bookService.getAuthors()).thenReturn(authors);

        mockMvc.perform(get("/api/books/authors")
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0]").value("James Stewart"))
        .andExpect(jsonPath("$[1]").value("Miguel de Cervantes"));
    }

    @Test
    void shouldReturnBookByTitle() throws Exception {
        Book book = new Book(2, "El Quijote", "Miguel de Cervantes", 1605);
        when(bookService.getBookByTitle("El Quijote")).thenReturn(book);

        mockMvc.perform(get("/api/books/title/{title}", "El Quijote")
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.title").value("El Quijote"))
        .andExpect(jsonPath("$.author").value("Miguel de Cervantes"))
        .andExpect(jsonPath("$.year").value(1605));
    }

    @Test
    void shouldReturnBookById() throws Exception {
        Book book = new Book(1, "Cálculo de una variable", "James Stewart", 1987);
        when(bookService.getBookById(1)).thenReturn(book);

        mockMvc.perform(get("/api/books/{id}", 1)
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Cálculo de una variable"))
        .andExpect(jsonPath("$.author").value("James Stewart"))
        .andExpect(jsonPath("$.year").value(1987));
    }

    @Test
    void shouldCreateBook() throws Exception {
        Book createdBook = new Book(3, "Rayuela", "Julio Cortázar", 1963);
        when(bookService.createBook(Mockito.any(Book.class))).thenReturn(createdBook);

        mockMvc.perform(post("/api/books")
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .content("{\"title\":\"Rayuela\",\"author\":\"Julio Cortázar\",\"year\":1963}"))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "http://localhost/api/books/3"))
        .andExpect(jsonPath("$.id").value(3))
        .andExpect(jsonPath("$.title").value("Rayuela"))
        .andExpect(jsonPath("$.author").value("Julio Cortázar"))
        .andExpect(jsonPath("$.year").value(1963));
    }

    @Test
    void shouldUpdateBookUsingIdFromPath() throws Exception {
        when(bookService.updateBook(Mockito.any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/api/books/{id}", 2)
        .header("Authorization", "Basic YWRtaW46MTIzNA==")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .content("{\"id\":99,\"title\":\"Rayuela\",\"author\":\"Julio Cortázar\",\"year\":1963}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.title").value("Rayuela"))
        .andExpect(jsonPath("$.author").value("Julio Cortázar"))
        .andExpect(jsonPath("$.year").value(1963));
    }

    @Test
    void shouldDeleteBookByTitle() throws Exception {
        mockMvc.perform(delete("/api/books/title/{title}", "Rayuela")
        .header("Authorization", "Basic YWRtaW46MTIzNA=="))
        .andExpect(status().isNoContent());

        verify(bookService).deleteBookByTitle("Rayuela");
    }

    @Test
    void shouldDeleteBookById() throws Exception {
        mockMvc.perform(delete("/api/books/{id}", 3)
        .header("Authorization", "Basic YWRtaW46MTIzNA=="))
        .andExpect(status().isNoContent());

        verify(bookService).deleteBookById(3);
    }
}
