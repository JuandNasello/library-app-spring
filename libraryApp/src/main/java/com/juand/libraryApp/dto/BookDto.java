package com.juand.libraryApp.dto;

import com.juand.libraryApp.model.Book;

public class BookDto {

    private int id;
    private String title;
    private String author;
    private Integer year;

    public BookDto() {
    }

    public BookDto(int id, String title, String author, Integer year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public static BookDto fromEntity(Book book) {
        return new BookDto(book.getId(), book.getTitle(), book.getAuthor(), book.getYear());
    }

    public Book toEntity() {
        return new Book(id, title, author, year);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}