package com.juand.libraryApp.dto;

import com.juand.libraryApp.model.User;
import java.util.List;
import java.util.stream.Collectors;

public class UserDto {

    private int id;
    private String userName;
    private List<LoanDto> loans;

    public UserDto() {
    }

    public UserDto(int id, String userName, List<LoanDto> loans) {
        this.id = id;
        this.userName = userName;
        this.loans = loans;
    }

    public static UserDto fromEntity(User user) {
        List<LoanDto> loans = user.getLoans().stream()
                .map(LoanDto::fromEntity)
                .collect(Collectors.toList());
        return new UserDto(user.getId(), user.getUserName(), loans);
    }

    public User toEntity() {
        User user = new User(id, userName);
        if (loans != null) {
            user.setLoans(loans.stream()
                    .map(loan -> loan.toEntity(user))
                    .collect(Collectors.toList()));
        }
        return user;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public List<LoanDto> getLoans() {
        return loans;
    }

    public void setLoans(List<LoanDto> loans) {
        this.loans = loans;
    }
}