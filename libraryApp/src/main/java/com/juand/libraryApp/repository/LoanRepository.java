package com.juand.libraryApp.repository;

import com.juand.libraryApp.model.Loan;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Integer> {

    Optional<Loan> findByBookId(Integer bookId);
}