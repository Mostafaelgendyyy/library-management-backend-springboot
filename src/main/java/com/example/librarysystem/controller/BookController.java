package com.example.librarysystem.controller;

import com.example.librarysystem.dto.BookDto;
import com.example.librarysystem.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    // Public - Get all books
    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks() {
        List<BookDto> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
    
    // Public - Get book by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id, HttpServletRequest request) {
        Optional<BookDto> book = bookService.getBookById(id);
        if (book.isPresent()) {
            return ResponseEntity.ok(book.get());
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.NOT_FOUND.value());
            errorResponse.put("error", "Book Not Found");
            errorResponse.put("message", "Book with ID " + id + " does not exist");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    // Public - Get book by ISBN
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<?> getBookByIsbn(@PathVariable String isbn, HttpServletRequest request) {
        Optional<BookDto> book = bookService.getBookByIsbn(isbn);
        if (book.isPresent()) {
            return ResponseEntity.ok(book.get());
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.NOT_FOUND.value());
            errorResponse.put("error", "Book Not Found");
            errorResponse.put("message", "Book with ISBN '" + isbn + "' does not exist");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    // Public - Get available books
    @GetMapping("/available")
    public ResponseEntity<List<BookDto>> getAvailableBooks() {
        List<BookDto> books = bookService.getAvailableBooks();
        return ResponseEntity.ok(books);
    }
    
    // Public - Get out of stock books
    @GetMapping("/out-of-stock")
    public ResponseEntity<List<BookDto>> getOutOfStockBooks() {
        List<BookDto> books = bookService.getOutOfStockBooks();
        return ResponseEntity.ok(books);
    }
    
    // Public - Search books by title
    @GetMapping("/search/title")
    public ResponseEntity<List<BookDto>> searchBooksByTitle(@RequestParam String title) {
        List<BookDto> books = bookService.searchBooksByTitle(title);
        return ResponseEntity.ok(books);
    }
    
    // Public - Search books by author
    @GetMapping("/search/author")
    public ResponseEntity<List<BookDto>> searchBooksByAuthor(@RequestParam String authorName) {
        List<BookDto> books = bookService.searchBooksByAuthor(authorName);
        return ResponseEntity.ok(books);
    }
    
    // Public - Search books by category
    @GetMapping("/search/category")
    public ResponseEntity<List<BookDto>> searchBooksByCategory(@RequestParam String categoryName) {
        List<BookDto> books = bookService.searchBooksByCategory(categoryName);
        return ResponseEntity.ok(books);
    }
    
    // Public - Search books by publisher
    @GetMapping("/search/publisher")
    public ResponseEntity<List<BookDto>> searchBooksByPublisher(@RequestParam String publisherName) {
        List<BookDto> books = bookService.searchBooksByPublisher(publisherName);
        return ResponseEntity.ok(books);
    }
    
    // Public - Get books by publication year
    @GetMapping("/year/{year}")
    public ResponseEntity<List<BookDto>> getBooksByPublicationYear(@PathVariable Integer year) {
        List<BookDto> books = bookService.getBooksByPublicationYear(year);
        return ResponseEntity.ok(books);
    }
    
    // Public - Get books by language
    @GetMapping("/language/{language}")
    public ResponseEntity<List<BookDto>> getBooksByLanguage(@PathVariable String language) {
        List<BookDto> books = bookService.getBooksByLanguage(language);
        return ResponseEntity.ok(books);
    }
    
    // ADMIN, LIBRARIAN - Create new book
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> createBook(@Valid @RequestBody BookDto bookDto, HttpServletRequest request) {
        try {
            BookDto createdBook = bookService.createBook(bookDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Book Creation Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Update book
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @Valid @RequestBody BookDto bookDto, HttpServletRequest request) {
        try {
            BookDto updatedBook = bookService.updateBook(id, bookDto);
            return ResponseEntity.ok(updatedBook);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Book Update Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Delete book
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> deleteBook(@PathVariable Long id, HttpServletRequest request) {
        try {
            bookService.deleteBook(id);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("message", "Book deleted successfully");
            successResponse.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(successResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Book Deletion Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
