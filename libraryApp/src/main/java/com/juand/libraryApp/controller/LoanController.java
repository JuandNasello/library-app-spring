package com.juand.libraryApp.controller;

import com.juand.libraryApp.dto.BookDto;
import com.juand.libraryApp.model.Book;
import com.juand.libraryApp.service.LoanService;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/books")
public class LoanController {

	private final LoanService loanService;

	public LoanController(LoanService loanService) {
		this.loanService = loanService;
	}

	@GetMapping("/loan-queue")
	public List<BookDto> getLoanQueue() {
		return loanService.getLoanQueue().stream()
				.map(BookDto::fromEntity)
				.collect(Collectors.toList());
	}

	@GetMapping("/loan-queue/next")
	public BookDto getNextBookInLoanQueue() {
		return BookDto.fromEntity(loanService.getNextBookInLoanQueue());
	}

	@GetMapping("/loans")
	public Map<String, List<BookDto>> getLoanedBooksByUser() {
		Map<String, List<BookDto>> loans = new HashMap<>();
		for (Map.Entry<String, List<Book>> entry : loanService.getLoanedBooksByUser().entrySet()) {
			loans.put(entry.getKey(), entry.getValue().stream()
					.map(BookDto::fromEntity)
					.collect(Collectors.toList()));
		}
		return loans;
	}

	@PostMapping("/loan-queue/{id}")
	public ResponseEntity<BookDto> addBookToLoanQueue(@PathVariable Integer id) {
		BookDto createdBook = BookDto.fromEntity(loanService.addBookToLoanQueue(id));

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.build()
				.toUri();

		return ResponseEntity.created(location).body(createdBook);
	}

	@PostMapping("/loans/{userName}")
	public ResponseEntity<BookDto> loanNextBookToUser(@PathVariable String userName) {
		BookDto createdBook = BookDto.fromEntity(loanService.loanNextBookToUser(userName));

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.build()
				.toUri();

		return ResponseEntity.created(location).body(createdBook);
	}

	@DeleteMapping("/loans/{id}")
	public BookDto returnLoanedBook(@PathVariable Integer id) {
		return BookDto.fromEntity(loanService.returnLoanedBook(id));
	}
}
