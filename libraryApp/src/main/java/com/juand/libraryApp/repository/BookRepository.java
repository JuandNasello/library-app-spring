package com.juand.libraryApp.repository;

import com.juand.libraryApp.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Integer> {

    public Book findByTitleIgnoreCase(String title);
}
