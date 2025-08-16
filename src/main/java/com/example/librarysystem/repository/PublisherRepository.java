package com.example.librarysystem.repository;

import com.example.librarysystem.entity.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {
    
    Optional<Publisher> findByName(String name);
    
    Optional<Publisher> findByPublisherCode(String publisherCode);
    
    List<Publisher> findByNameContainingIgnoreCase(String name);
    
    List<Publisher> findByNameContaining(String name);
    
    List<Publisher> findByFoundedYear(Integer foundedYear);
    
    List<Publisher> findByFoundedYearBetween(Integer startYear, Integer endYear);
    
    List<Publisher> findByCountry(String country);
    
    List<Publisher> findByCountryContainingIgnoreCase(String country);
    
    List<Publisher> findByCity(String city);
    
    List<Publisher> findByCityContainingIgnoreCase(String city);
    
    List<Publisher> findByIsActiveTrue();
    
    List<Publisher> findByIsActiveTrueOrderByNameAsc();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.books IS NOT EMPTY ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithBooks();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.books IS EMPTY ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithoutBooks();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.foundedYear IS NOT NULL ORDER BY p.foundedYear ASC")
    List<Publisher> findActivePublishersOrderByFoundedYear();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.foundedYear <= :year ORDER BY p.foundedYear DESC")
    List<Publisher> findActivePublishersFoundedBefore(@Param("year") Integer year);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.foundedYear >= :year ORDER BY p.foundedYear ASC")
    List<Publisher> findActivePublishersFoundedAfter(@Param("year") Integer year);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.description LIKE %:keyword% ORDER BY p.name ASC")
    List<Publisher> findActivePublishersByDescriptionKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.specializations LIKE %:keyword% ORDER BY p.name ASC")
    List<Publisher> findActivePublishersBySpecializationsKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.awards LIKE %:keyword% ORDER BY p.name ASC")
    List<Publisher> findActivePublishersByAwardsKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword% OR p.specializations LIKE %:keyword%) ORDER BY p.name ASC")
    List<Publisher> searchActivePublishers(@Param("keyword") String keyword);
    
    // Removed problematic queries that use .size on collections
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.email IS NOT NULL ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithEmail();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.website IS NOT NULL ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithWebsite();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.contactPerson IS NOT NULL ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithContactPerson();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.ceoName IS NOT NULL ORDER BY p.name ASC")
    List<Publisher> findActivePublishersWithCEO();
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.foundedYear IS NOT NULL AND p.foundedYear < :year ORDER BY p.foundedYear ASC")
    List<Publisher> findEstablishedPublishers(@Param("year") Integer year);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.foundedYear IS NOT NULL AND p.foundedYear >= :year ORDER BY p.foundedYear ASC")
    List<Publisher> findNewPublishers(@Param("year") Integer year);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.country = :country ORDER BY p.name ASC")
    List<Publisher> findActivePublishersByCountry(@Param("country") String country);
    
    @Query("SELECT p FROM Publisher p WHERE p.isActive = true AND p.city = :city ORDER BY p.name ASC")
    List<Publisher> findActivePublishersByCity(@Param("city") String city);
    
    @Query("SELECT DISTINCT p.country FROM Publisher p WHERE p.isActive = true AND p.country IS NOT NULL ORDER BY p.country ASC")
    List<String> findDistinctCountries();
    
    @Query("SELECT DISTINCT p.city FROM Publisher p WHERE p.isActive = true AND p.city IS NOT NULL ORDER BY p.city ASC")
    List<String> findDistinctCities();
    
    boolean existsByName(String name);
    
    boolean existsByPublisherCode(String publisherCode);
    
    boolean existsByEmail(String email);
}
