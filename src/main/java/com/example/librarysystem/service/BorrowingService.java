package com.example.librarysystem.service;

import com.example.librarysystem.dto.BorrowingRequestDto;
import com.example.librarysystem.dto.MemberDto;
import com.example.librarysystem.dto.BookDto;
import com.example.librarysystem.dto.UserDto;
import com.example.librarysystem.entity.*;
import com.example.librarysystem.repository.BorrowingTransactionRepository;
import com.example.librarysystem.repository.MemberRepository;
import com.example.librarysystem.repository.BookRepository;
import com.example.librarysystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BorrowingService {
    
    @Autowired
    private BorrowingTransactionRepository borrowingTransactionRepository;
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private BookService bookService;
    
    @Autowired
    private UserService userService;
    
    public List<BorrowingTransaction> getAllTransactions() {
        return borrowingTransactionRepository.findAll();
    }
    
    public Optional<BorrowingTransaction> getTransactionById(Long id) {
        return borrowingTransactionRepository.findById(id);
    }
    
    public List<BorrowingTransaction> getTransactionsByMember(Long memberId) {
        return borrowingTransactionRepository.findByMemberId(memberId);
    }
    
    public List<BorrowingTransaction> getTransactionsByBook(Long bookId) {
        return borrowingTransactionRepository.findByBookId(bookId);
    }
    
    public List<BorrowingTransaction> getActiveBorrowingsByMember(Long memberId) {
        return borrowingTransactionRepository.findActiveBorrowingsByMember(memberId);
    }
    
    public List<BorrowingTransaction> getOverdueTransactions() {
        return borrowingTransactionRepository.findOverdueTransactions(LocalDate.now());
    }
    
    public List<BorrowingTransaction> getUnpaidFines() {
        return borrowingTransactionRepository.findUnpaidFines();
    }
    
    public BorrowingTransaction borrowBook(BorrowingRequestDto requestDto) {
        // Validate member
        Optional<MemberDto> memberDto = memberService.getMemberById(requestDto.getMemberId());
        if (memberDto.isEmpty()) {
            throw new RuntimeException("Member not found");
        }
        
        if (memberDto.get().getStatus() != MembershipStatus.ACTIVE) {
            throw new RuntimeException("Member is not active");
        }
        
        if (memberDto.get().getCurrentBooksBorrowed() >= memberDto.get().getMaxBooksAllowed()) {
            throw new RuntimeException("Member has reached maximum books limit");
        }
        
        // Check if member has unpaid fines
        double totalUnpaidFines = getTotalUnpaidFinesForMember(requestDto.getMemberId());
        if (totalUnpaidFines > 0) {
            throw new RuntimeException("Member has unpaid fines of $" + String.format("%.2f", totalUnpaidFines) + ". Please pay fines before borrowing.");
        }
        
        // Validate book
        Optional<BookDto> bookDto = bookService.getBookById(requestDto.getBookId());
        if (bookDto.isEmpty()) {
            throw new RuntimeException("Book not found");
        }
        
        Integer availableCopies = bookDto.get().getAvailableCopies();
        if (availableCopies == null || availableCopies <= 0) {
            throw new RuntimeException("Book is not available");
        }
        
        // Validate user
        Optional<UserDto> userDto = userService.getUserById(requestDto.getBorrowedByUserId());
        if (userDto.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        // Check if member already has this book borrowed
        Optional<BorrowingTransaction> existingBorrowing = borrowingTransactionRepository
                .findActiveBorrowingByBookAndMember(requestDto.getBookId(), requestDto.getMemberId());
        if (existingBorrowing.isPresent()) {
            throw new RuntimeException("Member already has this book borrowed");
        }
        
        // Fetch managed entities from database
        Optional<Member> member = memberRepository.findById(requestDto.getMemberId());
        Optional<Book> book = bookRepository.findById(requestDto.getBookId());
        Optional<User> user = userRepository.findById(requestDto.getBorrowedByUserId());
        
        if (member.isEmpty() || book.isEmpty() || user.isEmpty()) {
            throw new RuntimeException("One or more entities not found in database");
        }
        
        // Create borrowing transaction
        BorrowingTransaction transaction = new BorrowingTransaction();
        transaction.setMember(member.get());
        transaction.setBook(book.get());
        transaction.setBorrowedByUser(user.get());
        transaction.setBorrowedDate(LocalDate.now());
        transaction.setDueDate(requestDto.getDueDate() != null ? requestDto.getDueDate() : LocalDate.now().plusDays(14));
        transaction.setStatus(TransactionStatus.BORROWED);
        transaction.setNotes(requestDto.getNotes());
        
        BorrowingTransaction savedTransaction = borrowingTransactionRepository.save(transaction);
        
        // Update book availability
        bookService.updateBookAvailability(requestDto.getBookId(), -1);
        
        // Update member's current books borrowed
        memberService.updateCurrentBooksBorrowed(requestDto.getMemberId(), 1);
        
        return savedTransaction;
    }
    
    public BorrowingTransaction returnBook(Long transactionId, Long returnedToUserId) {
        Optional<BorrowingTransaction> transaction = borrowingTransactionRepository.findById(transactionId);
        if (transaction.isEmpty()) {
            throw new RuntimeException("Transaction not found");
        }
        
        BorrowingTransaction borrowingTransaction = transaction.get();
        if (borrowingTransaction.getStatus() != TransactionStatus.BORROWED) {
            throw new RuntimeException("Book is not currently borrowed");
        }
        
        // Validate user
        Optional<UserDto> userDto = userService.getUserById(returnedToUserId);
        if (userDto.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        // Fetch managed user entity from database
        Optional<User> user = userRepository.findById(returnedToUserId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found in database");
        }
        
        // Update transaction
        borrowingTransaction.setReturnedDate(LocalDate.now());
        borrowingTransaction.setReturnedToUser(user.get());
        borrowingTransaction.setStatus(TransactionStatus.RETURNED);
        
        // Calculate fine if overdue
        if (borrowingTransaction.getDueDate().isBefore(LocalDate.now())) {
            long daysOverdue = LocalDate.now().toEpochDay() - borrowingTransaction.getDueDate().toEpochDay();
            double fineAmount = daysOverdue * 0.50; // $0.50 per day
            borrowingTransaction.setFineAmount(fineAmount);
        }
        
        BorrowingTransaction savedTransaction = borrowingTransactionRepository.save(borrowingTransaction);
        
        // Update book availability
        bookService.updateBookAvailability(borrowingTransaction.getBook().getId(), 1);
        
        // Update member's current books borrowed
        memberService.updateCurrentBooksBorrowed(borrowingTransaction.getMember().getId(), -1);
        
        return savedTransaction;
    }
    
    public void payFine(Long transactionId) {
        Optional<BorrowingTransaction> transaction = borrowingTransactionRepository.findById(transactionId);
        if (transaction.isEmpty()) {
            throw new RuntimeException("Transaction not found");
        }
        
        BorrowingTransaction borrowingTransaction = transaction.get();
        
        // Check if there's actually a fine to pay
        if (borrowingTransaction.getFineAmount() == null || borrowingTransaction.getFineAmount() <= 0) {
            throw new RuntimeException("No fine amount to pay for this transaction");
        }
        
        // Check if fine is already paid
        if (borrowingTransaction.isFinePaid()) {
            throw new RuntimeException("Fine is already paid for this transaction");
        }
        
        // Mark fine as paid
        borrowingTransaction.setFinePaid(true);
        borrowingTransactionRepository.save(borrowingTransaction);
    }
    
    public List<BorrowingTransaction> getTransactionsBetweenDates(LocalDate startDate, LocalDate endDate) {
        return borrowingTransactionRepository.findTransactionsBetweenDates(startDate, endDate);
    }
    
    public List<BorrowingTransaction> getReturnsBetweenDates(LocalDate startDate, LocalDate endDate) {
        return borrowingTransactionRepository.findReturnsBetweenDates(startDate, endDate);
    }
    
    public List<BorrowingTransaction> getUnpaidFinesByMember(Long memberId) {
        return borrowingTransactionRepository.findUnpaidFinesByMember(memberId);
    }
    
    /**
     * Calculate and update fines for all overdue books
     * This method should be called daily (e.g., via a scheduled task)
     */
    public void calculateDailyFines() {
        List<BorrowingTransaction> overdueTransactions = getOverdueTransactions();
        
        for (BorrowingTransaction transaction : overdueTransactions) {
            if (transaction.getStatus() == TransactionStatus.BORROWED) {
                long daysOverdue = LocalDate.now().toEpochDay() - transaction.getDueDate().toEpochDay();
                double fineAmount = daysOverdue * 0.50; // $0.50 per day
                
                // Update fine amount if it's different from current
                if (transaction.getFineAmount() == null || transaction.getFineAmount() != fineAmount) {
                    transaction.setFineAmount(fineAmount);
                    borrowingTransactionRepository.save(transaction);
                }
            }
        }
    }
    
    /**
     * Get total unpaid fines for a member
     */
    public double getTotalUnpaidFinesForMember(Long memberId) {
        List<BorrowingTransaction> unpaidFines = getUnpaidFinesByMember(memberId);
        return unpaidFines.stream()
                .mapToDouble(transaction -> transaction.getFineAmount() != null ? transaction.getFineAmount() : 0.0)
                .sum();
    }
}
