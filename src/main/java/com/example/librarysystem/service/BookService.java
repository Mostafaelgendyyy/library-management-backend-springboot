package com.example.librarysystem.service;

import com.example.librarysystem.dto.BookDto;
import com.example.librarysystem.entity.*;
import com.example.librarysystem.repository.AuthorRepository;
import com.example.librarysystem.repository.BookRepository;
import com.example.librarysystem.repository.CategoryRepository;
import com.example.librarysystem.repository.PublisherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private AuthorRepository authorRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private PublisherRepository publisherRepository;
    
    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public Optional<BookDto> getBookById(Long id) {
        return bookRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<BookDto> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(this::convertToDto);
    }
    
    public List<BookDto> getAvailableBooks() {
        return bookRepository.findAvailableBooks().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> searchBooksByAuthor(String authorName) {
        return bookRepository.findByAuthorNameContaining(authorName).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> searchBooksByCategory(String categoryName) {
        return bookRepository.findByCategoryNameContaining(categoryName).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> searchBooksByPublisher(String publisherName) {
        return bookRepository.findByPublisherNameContaining(publisherName).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getBooksByPublicationYear(Integer year) {
        return bookRepository.findByPublicationYear(year).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getBooksByLanguage(String language) {
        return bookRepository.findByLanguage(language).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getOutOfStockBooks() {
        return bookRepository.findOutOfStockBooks().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public BookDto createBook(BookDto bookDto) {
        if (bookRepository.existsByIsbn(bookDto.getIsbn())) {
            throw new RuntimeException("ISBN already exists");
        }
        
        Book book = convertToEntity(bookDto);
        Book savedBook = bookRepository.save(book);
        return convertToDto(savedBook);
    }
    
    public BookDto updateBook(Long id, BookDto bookDto) {
        Optional<Book> existingBook = bookRepository.findById(id);
        if (existingBook.isEmpty()) {
            throw new RuntimeException("Book not found");
        }
        
        Book book = existingBook.get();
        book.setTitle(bookDto.getTitle());
        book.setIsbn(bookDto.getIsbn());
        book.setPublicationYear(bookDto.getPublicationYear());
        book.setEdition(bookDto.getEdition());
        book.setSummary(bookDto.getSummary());
        book.setCoverImageUrl(bookDto.getCoverImageUrl());
        book.setLanguage(bookDto.getLanguage());
        book.setPages(bookDto.getPageCount());
        
        // Handle total copies update
        Integer newTotalCopies = bookDto.getTotalCopies();
        if (newTotalCopies != null) {
            book.setTotalCopies(newTotalCopies);
        }
        
        // Handle available copies update with validation
        Integer newAvailableCopies = bookDto.getAvailableCopies();
        if (newAvailableCopies != null) {
            Integer currentTotalCopies = book.getTotalCopies();
            if (newAvailableCopies > currentTotalCopies) {
                throw new RuntimeException("Available copies cannot exceed total copies");
            }
            book.setAvailableCopies(newAvailableCopies);
        }
        
        book.setLocation(bookDto.getLocation());
        book.setStatus(bookDto.getStatus());
        
        // Update relationships
        if (bookDto.getPublisherId() != null) {
            Optional<Publisher> publisher = publisherRepository.findById(bookDto.getPublisherId());
            publisher.ifPresent(book::setPublisher);
        }
        
        // Update authors
        if (bookDto.getAuthorIds() != null) {
            Set<Author> authors = new HashSet<>();
            for (Long authorId : bookDto.getAuthorIds()) {
                Optional<Author> author = authorRepository.findById(authorId);
                author.ifPresent(authors::add);
            }
            book.setAuthors(authors);
        }
        
        // Update categories
        if (bookDto.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>();
            for (Long categoryId : bookDto.getCategoryIds()) {
                Optional<Category> category = categoryRepository.findById(categoryId);
                category.ifPresent(categories::add);
            }
            book.setCategories(categories);
        }
        
        Book savedBook = bookRepository.save(book);
        return convertToDto(savedBook);
    }
    
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found");
        }
        bookRepository.deleteById(id);
    }
    
    public void updateBookAvailability(Long bookId, int change) {
        Optional<Book> book = bookRepository.findById(bookId);
        if (book.isPresent()) {
            Book b = book.get();
            int newAvailableCopies = b.getAvailableCopies() + change;
            
            // Validate that available copies cannot go below 0
            if (newAvailableCopies < 0) {
                throw new RuntimeException("Cannot reduce available copies below 0");
            }
            
            // Validate that available copies cannot exceed total copies
            if (newAvailableCopies > b.getTotalCopies()) {
                throw new RuntimeException("Available copies cannot exceed total copies");
            }
            
            b.setAvailableCopies(newAvailableCopies);
            
            // Update book status based on availability
            if (newAvailableCopies == 0) {
                b.setStatus(BookStatus.BORROWED); // All copies are borrowed
            } else {
                b.setStatus(BookStatus.AVAILABLE); // Some or all copies available
            }
            
            bookRepository.save(b);
        }
    }
    
    private BookDto convertToDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setEdition(book.getEdition());
        dto.setSummary(book.getSummary());
        dto.setCoverImageUrl(book.getCoverImageUrl());
        dto.setLanguage(book.getLanguage());
        dto.setPageCount(book.getPages());
        dto.setTotalCopies(book.getTotalCopies() != null ? book.getTotalCopies() : 1);
        dto.setAvailableCopies(book.getAvailableCopies() != null ? book.getAvailableCopies() : 1);
        dto.setLocation(book.getLocation());
        dto.setStatus(book.getStatus());
        
        if (book.getPublisher() != null) {
            dto.setPublisherId(book.getPublisher().getId());
        }
        
        if (book.getAuthors() != null) {
            dto.setAuthorIds(book.getAuthors().stream()
                    .map(Author::getId)
                    .collect(Collectors.toSet()));
        }
        
        if (book.getCategories() != null) {
            dto.setCategoryIds(book.getCategories().stream()
                    .map(Category::getId)
                    .collect(Collectors.toSet()));
        }
        
        return dto;
    }
    
    private Book convertToEntity(BookDto dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setPublicationYear(dto.getPublicationYear());
        book.setEdition(dto.getEdition());
        book.setSummary(dto.getSummary());
        book.setCoverImageUrl(dto.getCoverImageUrl());
        book.setLanguage(dto.getLanguage());
        book.setPages(dto.getPageCount());
        // Set total copies with default value
        Integer totalCopies = dto.getTotalCopies() != null ? dto.getTotalCopies() : 1;
        book.setTotalCopies(totalCopies);
        
        // Set available copies - if not provided, it should equal total copies for new books
        Integer availableCopies = dto.getAvailableCopies();
        if (availableCopies == null) {
            // For new books, all copies are available by default
            availableCopies = totalCopies;
        } else if (availableCopies > totalCopies) {
            // Validate that available copies cannot exceed total copies
            throw new RuntimeException("Available copies cannot exceed total copies");
        }
        book.setAvailableCopies(availableCopies);
        book.setLocation(dto.getLocation());
        book.setStatus(dto.getStatus() != null ? dto.getStatus() : BookStatus.AVAILABLE);
        
        // Set publisher
        if (dto.getPublisherId() != null) {
            Optional<Publisher> publisher = publisherRepository.findById(dto.getPublisherId());
            publisher.ifPresent(book::setPublisher);
        }
        
        // Set authors
        if (dto.getAuthorIds() != null) {
            Set<Author> authors = new HashSet<>();
            for (Long authorId : dto.getAuthorIds()) {
                Optional<Author> author = authorRepository.findById(authorId);
                author.ifPresent(authors::add);
            }
            book.setAuthors(authors);
        }
        
        // Set categories
        if (dto.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>();
            for (Long categoryId : dto.getCategoryIds()) {
                Optional<Category> category = categoryRepository.findById(categoryId);
                category.ifPresent(categories::add);
            }
            book.setCategories(categories);
        }
        
        return book;
    }
}
