package com.juand.libraryApp.service;

import com.juand.libraryApp.exception.custom.BookNotFoundException;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.repository.BookRepository;
import com.juand.libraryApp.exception.custom.InvalidBookException;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final Set<String> authors = new TreeSet<>();

    String hola = "";

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book createBook(Book book) {
        validateBook(book);
        Book savedBook = bookRepository.save(book);
        authors.add(savedBook.getAuthor());
        return savedBook;
    }

    public Set<String> getAuthors() {
        authors.clear();
        for (Book book : bookRepository.findAll()) {
            authors.add(book.getAuthor());
        }
        return new TreeSet<>(authors);
    }

    public List<Book> getAllBooks() {
        if (bookRepository.findAll().isEmpty()) {
            throw new BookNotFoundException("No hay libros disponibles.");
        }
        return bookRepository.findAll();
    }
    
    public Book getBookByTitle(String title) {
        Book book = bookRepository.findByTitleIgnoreCase(title);
        if (book == null) {
            throw new BookNotFoundException("El libro " + title + " no se encuentra en la biblioteca.");
        }
        return book;
    }

    public Book getBookById(Integer id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("El libro con ID " + id + " no se encuentra en la biblioteca."));
    }

    public Book updateBook(Book book) {
        if (!bookRepository.existsById(book.getId())) {
            throw new BookNotFoundException("El libro con ID " + book.getId() + " no se encuentra en la biblioteca.");
        }

        if (book.getTitle() != null) {
            if (!book.getTitle().trim().isEmpty()) {
                book.setTitle(book.getTitle().trim());
            } else {
                throw new InvalidBookException("El título del libro no puede estar vacío.");
            }
        }

        if (book.getAuthor() != null){
            if (!book.getAuthor().trim().isEmpty()) {
                book.setAuthor(book.getAuthor().trim());
            } else {
                throw new InvalidBookException("El autor del libro no puede estar vacío.");
            }
        }


        if (book.getYear() != null) {
            if (book.getYear() <= 0) {
                throw new InvalidBookException("El año de publicación del libro debe ser un número positivo.");
            } else if (book.getYear() > 2026) {
                throw new InvalidBookException("El año de publicación del libro no puede ser mayor a 2026.");
            }
            book.setYear(book.getYear());
        }

        return bookRepository.save(book);
    }

    public void deleteBookByTitle(String title) {
        Book book = bookRepository.findByTitleIgnoreCase(title);
        if (book == null) {
            throw new BookNotFoundException("El libro " + title + " no se encuentra en la biblioteca.");
        }
        bookRepository.delete(book);
    }

    public void deleteBookById(Integer id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("El libro con ID " + id + " no se encuentra en la biblioteca."));
        bookRepository.delete(book);
    }

    private void validateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new InvalidBookException("El título del libro no puede estar vacío.");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new InvalidBookException("El autor del libro no puede estar vacío.");
        }

        if (book.getYear() == null) {
            throw new InvalidBookException("El año de publicación del libro no puede ser nulo.");
        }

        if (book.getYear() <= 0) {
            throw new InvalidBookException("El año de publicación del libro debe ser un número positivo.");
        } else if (book.getYear() > 2026) {
            throw new InvalidBookException("El año de publicación del libro no puede ser mayor a 2026.");
        }
    }
}