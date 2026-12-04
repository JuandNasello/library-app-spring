package com.juand.libraryApp.dto;

import com.juand.libraryApp.model.Loan;
import com.juand.libraryApp.model.User;

public class LoanDto {

    private int id;
    private int userId;
    private String userName;
    private BookDto book;

    public LoanDto() {
    }

    public LoanDto(int id, int userId, String userName, BookDto book) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.book = book;
    }

    public static LoanDto fromEntity(Loan loan) {
        return new LoanDto(
                loan.getId(),
                loan.getUser().getId(),
                loan.getUser().getUserName(),
                BookDto.fromEntity(loan.getBook()));
    }

    public Loan toEntity(User user) {
        return new Loan(id, user, book.toEntity());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public BookDto getBook() {
        return book;
    }

    public void setBook(BookDto book) {
        this.book = book;
    }
}