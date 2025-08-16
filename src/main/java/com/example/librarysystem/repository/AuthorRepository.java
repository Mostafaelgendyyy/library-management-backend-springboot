package com.example.librarysystem.repository;

import com.example.librarysystem.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    
    Optional<Author> findByFirstNameAndLastName(String firstName, String lastName);
    
    Optional<Author> findByPenName(String penName);
    
    List<Author> findByFirstNameContainingIgnoreCase(String firstName);
    
    List<Author> findByLastNameContainingIgnoreCase(String lastName);
    
    List<Author> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
    
    @Query("SELECT a FROM Author a WHERE a.firstName LIKE %:name% OR a.lastName LIKE %:name% OR a.penName LIKE %:name%")
    List<Author> findByNameContaining(@Param("name") String name);
    
    List<Author> findByNationality(String nationality);
    
    List<Author> findByNationalityContainingIgnoreCase(String nationality);
    
    List<Author> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<Author> findByDeathDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT a FROM Author a WHERE a.deathDate IS NULL")
    List<Author> findLivingAuthors();
    
    @Query("SELECT a FROM Author a WHERE a.deathDate IS NOT NULL")
    List<Author> findDeceasedAuthors();
    
    List<Author> findByIsActiveTrue();
    
    List<Author> findByIsActiveTrueOrderByLastNameAsc();
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.birthDate IS NOT NULL ORDER BY a.birthDate ASC")
    List<Author> findActiveAuthorsOrderByBirthDate();
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.biography LIKE %:keyword% ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsByBiographyKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.awards LIKE %:keyword% ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsByAwardsKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.education LIKE %:keyword% ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsByEducationKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.occupation LIKE %:keyword% ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsByOccupationKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.birthPlace LIKE %:keyword% ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsByBirthPlaceKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND (a.firstName LIKE %:keyword% OR a.lastName LIKE %:keyword% OR a.penName LIKE %:keyword% OR a.biography LIKE %:keyword%) ORDER BY a.lastName ASC")
    List<Author> searchActiveAuthors(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.birthDate >= :date ORDER BY a.birthDate ASC")
    List<Author> findActiveAuthorsBornAfter(@Param("date") LocalDate date);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.birthDate <= :date ORDER BY a.birthDate DESC")
    List<Author> findActiveAuthorsBornBefore(@Param("date") LocalDate date);
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.email IS NOT NULL ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsWithEmail();
    
    @Query("SELECT a FROM Author a WHERE a.isActive = true AND a.website IS NOT NULL ORDER BY a.lastName ASC")
    List<Author> findActiveAuthorsWithWebsite();
    
    boolean existsByFirstNameAndLastName(String firstName, String lastName);
    
    boolean existsByPenName(String penName);
    
    boolean existsByEmail(String email);
}
