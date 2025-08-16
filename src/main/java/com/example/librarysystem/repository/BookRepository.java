package com.example.librarysystem.repository;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByIsbn(String isbn);
    
    boolean existsByIsbn(String isbn);
    
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    List<Book> findByStatus(BookStatus status);
    
    List<Book> findByAvailableCopiesGreaterThan(Integer copies);
    
    @Query("SELECT b FROM Book b WHERE b.availableCopies > 0")
    List<Book> findAvailableBooks();
    
    @Query("SELECT b FROM Book b JOIN b.authors a WHERE a.firstName LIKE %:authorName% OR a.lastName LIKE %:authorName%")
    List<Book> findByAuthorNameContaining(@Param("authorName") String authorName);
    
    @Query("SELECT b FROM Book b JOIN b.categories c WHERE c.name LIKE %:categoryName%")
    List<Book> findByCategoryNameContaining(@Param("categoryName") String categoryName);
    
    @Query("SELECT b FROM Book b WHERE b.publisher.name LIKE %:publisherName%")
    List<Book> findByPublisherNameContaining(@Param("publisherName") String publisherName);
    
    @Query("SELECT b FROM Book b WHERE b.publicationYear = :year")
    List<Book> findByPublicationYear(@Param("year") Integer year);
    
    @Query("SELECT b FROM Book b WHERE b.language = :language")
    List<Book> findByLanguage(@Param("language") String language);
    
    @Query("SELECT b FROM Book b WHERE b.availableCopies = 0")
    List<Book> findOutOfStockBooks();
    
    @Query("SELECT b FROM Book b WHERE b.totalCopies > b.availableCopies")
    List<Book> findBorrowedBooks();
}
