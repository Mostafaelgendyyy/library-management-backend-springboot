package com.example.librarysystem.repository;

import com.example.librarysystem.entity.BorrowingTransaction;
import com.example.librarysystem.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingTransactionRepository extends JpaRepository<BorrowingTransaction, Long> {
    
    List<BorrowingTransaction> findByMemberId(Long memberId);
    
    List<BorrowingTransaction> findByBookId(Long bookId);
    
    List<BorrowingTransaction> findByStatus(TransactionStatus status);
    
    List<BorrowingTransaction> findByBorrowedByUserId(Long userId);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.member.id = :memberId AND bt.status = 'BORROWED'")
    List<BorrowingTransaction> findActiveBorrowingsByMember(@Param("memberId") Long memberId);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.book.id = :bookId AND bt.status = 'BORROWED'")
    List<BorrowingTransaction> findActiveBorrowingsByBook(@Param("bookId") Long bookId);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.dueDate < :date AND bt.status = 'BORROWED'")
    List<BorrowingTransaction> findOverdueTransactions(@Param("date") LocalDate date);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.borrowedDate BETWEEN :startDate AND :endDate")
    List<BorrowingTransaction> findTransactionsBetweenDates(@Param("startDate") LocalDate startDate, 
                                                           @Param("endDate") LocalDate endDate);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.returnedDate BETWEEN :startDate AND :endDate")
    List<BorrowingTransaction> findReturnsBetweenDates(@Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.fineAmount > 0 AND bt.finePaid = false")
    List<BorrowingTransaction> findUnpaidFines();
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.member.id = :memberId AND bt.fineAmount > 0 AND bt.finePaid = false")
    List<BorrowingTransaction> findUnpaidFinesByMember(@Param("memberId") Long memberId);
    
    @Query("SELECT bt FROM BorrowingTransaction bt WHERE bt.book.id = :bookId AND bt.member.id = :memberId AND bt.status = 'BORROWED'")
    Optional<BorrowingTransaction> findActiveBorrowingByBookAndMember(@Param("bookId") Long bookId, 
                                                                     @Param("memberId") Long memberId);
}
