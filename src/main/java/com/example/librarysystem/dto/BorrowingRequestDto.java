package com.example.librarysystem.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class BorrowingRequestDto {
    
    @NotNull(message = "Member ID is required")
    private Long memberId;
    
    @NotNull(message = "Book ID is required")
    private Long bookId;
    
    @NotNull(message = "Borrowed by user ID is required")
    private Long borrowedByUserId;
    
    private LocalDate dueDate;
    
    private String notes;
    
    // Constructors
    public BorrowingRequestDto() {}
    
    public BorrowingRequestDto(Long memberId, Long bookId, Long borrowedByUserId) {
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowedByUserId = borrowedByUserId;
    }
    
    // Getters and Setters
    public Long getMemberId() {
        return memberId;
    }
    
    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }
    
    public Long getBookId() {
        return bookId;
    }
    
    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
    
    public Long getBorrowedByUserId() {
        return borrowedByUserId;
    }
    
    public void setBorrowedByUserId(Long borrowedByUserId) {
        this.borrowedByUserId = borrowedByUserId;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
