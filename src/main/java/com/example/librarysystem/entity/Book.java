package com.example.librarysystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "books")
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;
    
    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^(?:ISBN(?:-1[03])?:? )?(?=[0-9X]{10}$|(?=(?:[0-9]+[- ]){3})[- 0-9X]{13}$|97[89][0-9]{10}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$)(?:97[89][- ]?)?[0-9]{1,5}[- ]?[0-9]+[- ]?[0-9]+[- ]?[0-9X]$", 
             message = "ISBN format is invalid")
    @Column(unique = true, nullable = false)
    private String isbn;
    
    @Column(name = "subtitle")
    private String subtitle;
    
    @Column(name = "series_name")
    private String seriesName;
    
    @Column(name = "series_number")
    private Integer seriesNumber;
    
    @Column(name = "publication_year")
    private Integer publicationYear;
    
    @Column(name = "publication_date")
    private String publicationDate;
    
    @Column(name = "edition")
    private String edition;
    
    @Column(name = "format")
    private String format; // Hardcover, Paperback, E-book, Audio, etc.
    
    @Column(name = "binding")
    private String binding;
    
    @Column(name = "dimensions")
    private String dimensions; // e.g., "8.5 x 11 inches"
    
    @Column(name = "weight")
    private Double weight; // in grams
    
    @Column(name = "pages")
    private Integer pages;
    
    @Column(name = "word_count")
    private Integer wordCount;
    
    @Column(name = "reading_level")
    private String readingLevel; // e.g., "Adult", "Young Adult", "Children"
    
    @Column(name = "target_audience")
    private String targetAudience;
    
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    @Column(name = "table_of_contents", columnDefinition = "TEXT")
    private String tableOfContents;
    
    @Column(name = "cover_image_url")
    private String coverImageUrl;
    
    @Column(name = "language")
    private String language;
    
    @Column(name = "original_language")
    private String originalLanguage;
    
    @Column(name = "translated_from")
    private String translatedFrom;
    
    @Column(name = "translator")
    private String translator;
    
    @Column(name = "illustrator")
    private String illustrator;
    
    @Column(name = "editor")
    private String editor;
    
    @Column(name = "foreword_by")
    private String forewordBy;
    
    @Column(name = "introduction_by")
    private String introductionBy;
    
    @Column(name = "afterword_by")
    private String afterwordBy;
    
    @Column(name = "awards", columnDefinition = "TEXT")
    private String awards;
    
    @Column(name = "reviews", columnDefinition = "TEXT")
    private String reviews;
    
    @Column(name = "price")
    private Double price;
    
    @Column(name = "currency")
    private String currency = "USD";
    
    @Column(name = "total_copies")
    @Min(value = 0, message = "Total copies cannot be negative")
    private Integer totalCopies = 1;
    
    @Column(name = "available_copies")
    @Min(value = 0, message = "Available copies cannot be negative")
    private Integer availableCopies = 1;
    
    @Column(name = "reserved_copies")
    @Min(value = 0, message = "Reserved copies cannot be negative")
    private Integer reservedCopies = 0;
    
    @Column(name = "location")
    private String location;
    
    @Column(name = "shelf_number")
    private String shelfNumber;
    
    @Column(name = "call_number")
    private String callNumber;
    
    @Column(name = "acquisition_date")
    private LocalDateTime acquisitionDate;
    
    @Column(name = "acquisition_source")
    private String acquisitionSource;
    
    @Column(name = "acquisition_cost")
    private Double acquisitionCost;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "book_status")
    private BookStatus status = BookStatus.AVAILABLE;
    
    @Column(name = "condition_notes")
    private String conditionNotes;
    
    @Column(name = "is_reference")
    private boolean isReference = false;
    
    @Column(name = "is_rare")
    private boolean isRare = false;
    
    @Column(name = "is_digital")
    private boolean isDigital = false;
    
    @Column(name = "digital_format")
    private String digitalFormat; // PDF, EPUB, MOBI, etc.
    
    @Column(name = "digital_url")
    private String digitalUrl;
    
    @Column(name = "tags")
    private String tags; // Comma-separated tags
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;
    
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "book_authors",
        joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<Author> authors = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "book_categories",
        joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (acquisitionDate == null) {
            acquisitionDate = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Book() {}
    
    public Book(String title, String isbn) {
        this.title = title;
        this.isbn = isbn;
    }
    
    // Helper methods
    public void addAuthor(Author author) {
        this.authors.add(author);
        author.getBooks().add(this);
    }
    
    public void removeAuthor(Author author) {
        this.authors.remove(author);
        author.getBooks().remove(this);
    }
    
    public void addCategory(Category category) {
        this.categories.add(category);
        category.getBooks().add(this);
    }
    
    public void removeCategory(Category category) {
        this.categories.remove(category);
        category.getBooks().remove(this);
    }
    
    public String getFullTitle() {
        if (subtitle != null && !subtitle.isEmpty()) {
            return title + ": " + subtitle;
        }
        return title;
    }
    
    public String getSeriesInfo() {
        if (seriesName != null && !seriesName.isEmpty()) {
            if (seriesNumber != null) {
                return seriesName + " #" + seriesNumber;
            }
            return seriesName;
        }
        return null;
    }
    
    public boolean isAvailable() {
        return availableCopies > 0 && status == BookStatus.AVAILABLE;
    }
    
    public boolean isOverdue() {
        return status == BookStatus.BORROWED;
    }
    
    public Integer getBorrowedCopies() {
        return totalCopies - availableCopies - reservedCopies;
    }
    
    public Double getAvailabilityPercentage() {
        if (totalCopies == 0) return 0.0;
        return (double) availableCopies / totalCopies * 100;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getSubtitle() {
        return subtitle;
    }
    
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    
    public String getSeriesName() {
        return seriesName;
    }
    
    public void setSeriesName(String seriesName) {
        this.seriesName = seriesName;
    }
    
    public Integer getSeriesNumber() {
        return seriesNumber;
    }
    
    public void setSeriesNumber(Integer seriesNumber) {
        this.seriesNumber = seriesNumber;
    }
    
    public Integer getPublicationYear() {
        return publicationYear;
    }
    
    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }
    
    public String getPublicationDate() {
        return publicationDate;
    }
    
    public void setPublicationDate(String publicationDate) {
        this.publicationDate = publicationDate;
    }
    
    public String getEdition() {
        return edition;
    }
    
    public void setEdition(String edition) {
        this.edition = edition;
    }
    
    public String getFormat() {
        return format;
    }
    
    public void setFormat(String format) {
        this.format = format;
    }
    
    public String getBinding() {
        return binding;
    }
    
    public void setBinding(String binding) {
        this.binding = binding;
    }
    
    public String getDimensions() {
        return dimensions;
    }
    
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }
    
    public Double getWeight() {
        return weight;
    }
    
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    public Integer getPages() {
        return pages;
    }
    
    public void setPages(Integer pages) {
        this.pages = pages;
    }
    
    public Integer getWordCount() {
        return wordCount;
    }
    
    public void setWordCount(Integer wordCount) {
        this.wordCount = wordCount;
    }
    
    public String getReadingLevel() {
        return readingLevel;
    }
    
    public void setReadingLevel(String readingLevel) {
        this.readingLevel = readingLevel;
    }
    
    public String getTargetAudience() {
        return targetAudience;
    }
    
    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public String getTableOfContents() {
        return tableOfContents;
    }
    
    public void setTableOfContents(String tableOfContents) {
        this.tableOfContents = tableOfContents;
    }
    
    public String getCoverImageUrl() {
        return coverImageUrl;
    }
    
    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public String getOriginalLanguage() {
        return originalLanguage;
    }
    
    public void setOriginalLanguage(String originalLanguage) {
        this.originalLanguage = originalLanguage;
    }
    
    public String getTranslatedFrom() {
        return translatedFrom;
    }
    
    public void setTranslatedFrom(String translatedFrom) {
        this.translatedFrom = translatedFrom;
    }
    
    public String getTranslator() {
        return translator;
    }
    
    public void setTranslator(String translator) {
        this.translator = translator;
    }
    
    public String getIllustrator() {
        return illustrator;
    }
    
    public void setIllustrator(String illustrator) {
        this.illustrator = illustrator;
    }
    
    public String getEditor() {
        return editor;
    }
    
    public void setEditor(String editor) {
        this.editor = editor;
    }
    
    public String getForewordBy() {
        return forewordBy;
    }
    
    public void setForewordBy(String forewordBy) {
        this.forewordBy = forewordBy;
    }
    
    public String getIntroductionBy() {
        return introductionBy;
    }
    
    public void setIntroductionBy(String introductionBy) {
        this.introductionBy = introductionBy;
    }
    
    public String getAfterwordBy() {
        return afterwordBy;
    }
    
    public void setAfterwordBy(String afterwordBy) {
        this.afterwordBy = afterwordBy;
    }
    
    public String getAwards() {
        return awards;
    }
    
    public void setAwards(String awards) {
        this.awards = awards;
    }
    
    public String getReviews() {
        return reviews;
    }
    
    public void setReviews(String reviews) {
        this.reviews = reviews;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public Integer getTotalCopies() {
        return totalCopies;
    }
    
    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }
    
    public Integer getAvailableCopies() {
        return availableCopies;
    }
    
    public void setAvailableCopies(Integer availableCopies) {
        this.availableCopies = availableCopies;
    }
    
    public Integer getReservedCopies() {
        return reservedCopies;
    }
    
    public void setReservedCopies(Integer reservedCopies) {
        this.reservedCopies = reservedCopies;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getShelfNumber() {
        return shelfNumber;
    }
    
    public void setShelfNumber(String shelfNumber) {
        this.shelfNumber = shelfNumber;
    }
    
    public String getCallNumber() {
        return callNumber;
    }
    
    public void setCallNumber(String callNumber) {
        this.callNumber = callNumber;
    }
    
    public LocalDateTime getAcquisitionDate() {
        return acquisitionDate;
    }
    
    public void setAcquisitionDate(LocalDateTime acquisitionDate) {
        this.acquisitionDate = acquisitionDate;
    }
    
    public String getAcquisitionSource() {
        return acquisitionSource;
    }
    
    public void setAcquisitionSource(String acquisitionSource) {
        this.acquisitionSource = acquisitionSource;
    }
    
    public Double getAcquisitionCost() {
        return acquisitionCost;
    }
    
    public void setAcquisitionCost(Double acquisitionCost) {
        this.acquisitionCost = acquisitionCost;
    }
    
    public BookStatus getStatus() {
        return status;
    }
    
    public void setStatus(BookStatus status) {
        this.status = status;
    }
    
    public String getConditionNotes() {
        return conditionNotes;
    }
    
    public void setConditionNotes(String conditionNotes) {
        this.conditionNotes = conditionNotes;
    }
    
    public boolean isReference() {
        return isReference;
    }
    
    public void setReference(boolean reference) {
        isReference = reference;
    }
    
    public boolean isRare() {
        return isRare;
    }
    
    public void setRare(boolean rare) {
        isRare = rare;
    }
    
    public boolean isDigital() {
        return isDigital;
    }
    
    public void setDigital(boolean digital) {
        isDigital = digital;
    }
    
    public String getDigitalFormat() {
        return digitalFormat;
    }
    
    public void setDigitalFormat(String digitalFormat) {
        this.digitalFormat = digitalFormat;
    }
    
    public String getDigitalUrl() {
        return digitalUrl;
    }
    
    public void setDigitalUrl(String digitalUrl) {
        this.digitalUrl = digitalUrl;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public Publisher getPublisher() {
        return publisher;
    }
    
    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }
    
    public Set<Author> getAuthors() {
        return authors;
    }
    
    public void setAuthors(Set<Author> authors) {
        this.authors = authors;
    }
    
    public Set<Category> getCategories() {
        return categories;
    }
    
    public void setCategories(Set<Category> categories) {
        this.categories = categories;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
