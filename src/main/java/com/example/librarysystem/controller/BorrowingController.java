package com.example.librarysystem.controller;

import com.example.librarysystem.dto.BorrowingRequestDto;
import com.example.librarysystem.entity.BorrowingTransaction;
import com.example.librarysystem.service.BorrowingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/borrowing")
@CrossOrigin(origins = "*")
public class BorrowingController {
    
    @Autowired
    private BorrowingService borrowingService;
    
    // Public - Get all transactions
    @GetMapping
    public ResponseEntity<List<BorrowingTransaction>> getAllTransactions() {
        List<BorrowingTransaction> transactions = borrowingService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get transaction by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransactionById(@PathVariable Long id, HttpServletRequest request) {
        Optional<BorrowingTransaction> transaction = borrowingService.getTransactionById(id);
        if (transaction.isPresent()) {
            return ResponseEntity.ok(transaction.get());
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.NOT_FOUND.value());
            errorResponse.put("error", "Transaction Not Found");
            errorResponse.put("message", "Borrowing transaction with ID " + id + " does not exist");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    // Public - Get transactions by member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BorrowingTransaction>> getTransactionsByMember(@PathVariable Long memberId) {
        List<BorrowingTransaction> transactions = borrowingService.getTransactionsByMember(memberId);
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get transactions by book
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<BorrowingTransaction>> getTransactionsByBook(@PathVariable Long bookId) {
        List<BorrowingTransaction> transactions = borrowingService.getTransactionsByBook(bookId);
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get active borrowings by member
    @GetMapping("/member/{memberId}/active")
    public ResponseEntity<List<BorrowingTransaction>> getActiveBorrowingsByMember(@PathVariable Long memberId) {
        List<BorrowingTransaction> transactions = borrowingService.getActiveBorrowingsByMember(memberId);
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get overdue transactions
    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowingTransaction>> getOverdueTransactions() {
        List<BorrowingTransaction> transactions = borrowingService.getOverdueTransactions();
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get unpaid fines
    @GetMapping("/unpaid-fines")
    public ResponseEntity<List<BorrowingTransaction>> getUnpaidFines() {
        List<BorrowingTransaction> transactions = borrowingService.getUnpaidFines();
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get unpaid fines by member
    @GetMapping("/member/{memberId}/unpaid-fines")
    public ResponseEntity<List<BorrowingTransaction>> getUnpaidFinesByMember(@PathVariable Long memberId) {
        List<BorrowingTransaction> transactions = borrowingService.getUnpaidFinesByMember(memberId);
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get transactions between dates
    @GetMapping("/between-dates")
    public ResponseEntity<List<BorrowingTransaction>> getTransactionsBetweenDates(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<BorrowingTransaction> transactions = borrowingService.getTransactionsBetweenDates(startDate, endDate);
        return ResponseEntity.ok(transactions);
    }
    
    // Public - Get returns between dates
    @GetMapping("/returns/between-dates")
    public ResponseEntity<List<BorrowingTransaction>> getReturnsBetweenDates(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<BorrowingTransaction> transactions = borrowingService.getReturnsBetweenDates(startDate, endDate);
        return ResponseEntity.ok(transactions);
    }
    
    // ADMIN, LIBRARIAN, STAFF - Borrow a book
    @PostMapping("/borrow")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STAFF')")
    public ResponseEntity<?> borrowBook(@Valid @RequestBody BorrowingRequestDto requestDto, HttpServletRequest request) {
        try {
            BorrowingTransaction transaction = borrowingService.borrowBook(requestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Book Borrowing Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN, STAFF - Return a book
    @PostMapping("/return/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN', 'STAFF')")
    public ResponseEntity<?> returnBook(@PathVariable Long transactionId,
                                         @RequestParam Long returnedToUserId, 
                                         HttpServletRequest request) {
        try {
            BorrowingTransaction transaction = borrowingService.returnBook(transactionId, returnedToUserId);
            return ResponseEntity.ok(transaction);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Book Return Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Pay fine
    @PostMapping("/pay-fine/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> payFine(@PathVariable Long transactionId, HttpServletRequest request) {
        try {
            borrowingService.payFine(transactionId);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("message", "Fine paid successfully");
            successResponse.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(successResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Fine Payment Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
