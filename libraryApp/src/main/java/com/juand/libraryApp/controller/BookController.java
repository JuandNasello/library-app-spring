package com.juand.libraryApp.controller;

import com.juand.libraryApp.dto.BookDto;
import com.juand.libraryApp.service.BookService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookDto> getAllBooks() {
        return bookService.getAllBooks().stream()
                .map(BookDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/authors")
    public Set<String> getAuthors() {
        return bookService.getAuthors();
    }

    @GetMapping("/title/{title}")
    public BookDto getBookByTitle(@PathVariable String title) {
        return BookDto.fromEntity(bookService.getBookByTitle(title));
    }

    @GetMapping("/{id}")
    public BookDto getBookById(@PathVariable Integer id) {
        return BookDto.fromEntity(bookService.getBookById(id));
    }

    @PostMapping
    public ResponseEntity<BookDto> createBook(@RequestBody BookDto bookDto) {
        BookDto createdBook = BookDto.fromEntity(bookService.createBook(bookDto.toEntity()));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdBook.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(createdBook);
    }

    @PutMapping("/{id}")
    public BookDto updateBook(@PathVariable Integer id, @RequestBody BookDto bookDto) {
        bookDto.setId(id);
        return BookDto.fromEntity(bookService.updateBook(bookDto.toEntity()));
    }

    @DeleteMapping("/title/{title}")
    public ResponseEntity<Void> deleteBookByTitle(@PathVariable String title) {
        bookService.deleteBookByTitle(title);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookById(@PathVariable Integer id) {
        bookService.deleteBookById(id);
        return ResponseEntity.noContent().build();
    }
}
