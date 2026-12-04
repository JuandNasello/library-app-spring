package com.juand.libraryApp.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.juand.libraryApp.dto.BookDto;
import com.juand.libraryApp.model.Book;

class BookDtoTest {

    @Test
    void testBookDtoDefaultConstructor() {
        BookDto bookDto = new BookDto();
        assertEquals(0, bookDto.getId());
        assertEquals(null, bookDto.getTitle());
        assertEquals(null, bookDto.getAuthor());
        assertEquals(null, bookDto.getYear());
    }

    @Test
    void testBookDtoParameterizedConstructor() {
        BookDto bookDto = new BookDto(1, "Cálculo de una variable", "James Stewart", 1987);
        assertEquals(1, bookDto.getId());
        assertEquals("Cálculo de una variable", bookDto.getTitle());
        assertEquals("James Stewart", bookDto.getAuthor());
        assertEquals(1987, bookDto.getYear());
    }

    @Test
    void testBookDtoGettersAndSetters() {
        BookDto bookDto = new BookDto();
        bookDto.setId(1);
        bookDto.setTitle("Cálculo de una variable");
        bookDto.setAuthor("James Stewart");
        bookDto.setYear(1987);

        assertEquals(1, bookDto.getId());
        assertEquals("Cálculo de una variable", bookDto.getTitle());
        assertEquals("James Stewart", bookDto.getAuthor());
        assertEquals(1987, bookDto.getYear());
    }

    @Test
    void shouldCreateDtoFromEntity() {
        Book book = new Book(1, "Cálculo de una variable", "James Stewart", 1987);

        BookDto result = BookDto.fromEntity(book);

        assertEquals(1, result.getId());
        assertEquals("Cálculo de una variable", result.getTitle());
        assertEquals("James Stewart", result.getAuthor());
        assertEquals(1987, result.getYear());
    }

    @Test
    void shouldCreateEntityFromDto() {
        BookDto bookDto = new BookDto(1, "Cálculo de una variable", "James Stewart", 1987);

        Book result = bookDto.toEntity();

        assertEquals(1, result.getId());
        assertEquals("Cálculo de una variable", result.getTitle());
        assertEquals("James Stewart", result.getAuthor());
        assertEquals(1987, result.getYear());
    }
}