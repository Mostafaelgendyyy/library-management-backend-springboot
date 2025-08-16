package com.example.librarysystem.repository;

import com.example.librarysystem.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByName(String name);
    
    Optional<Category> findByCategoryCode(String categoryCode);
    
    List<Category> findByNameContainingIgnoreCase(String name);
    
    List<Category> findByNameContaining(String name);
    
    List<Category> findByParentId(Long parentId);
    
    List<Category> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    List<Category> findByParentIsNullOrderBySortOrderAsc();
    
    List<Category> findByLevel(Integer level);
    
    List<Category> findByLevelOrderBySortOrderAsc(Integer level);
    
    List<Category> findByIsActiveTrue();
    
    List<Category> findByIsActiveTrueAndParentIsNullOrderBySortOrderAsc();
    
    List<Category> findByIsActiveTrueAndParentIdOrderBySortOrderAsc(Long parentId);
    
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL ORDER BY c.sortOrder ASC")
    List<Category> findRootCategories();
    
    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId ORDER BY c.sortOrder ASC")
    List<Category> findChildrenByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT c FROM Category c WHERE c.level = :level ORDER BY c.sortOrder ASC")
    List<Category> findByLevelOrdered(@Param("level") Integer level);
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.parent IS NULL ORDER BY c.sortOrder ASC")
    List<Category> findActiveRootCategories();
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.parent.id = :parentId ORDER BY c.sortOrder ASC")
    List<Category> findActiveChildrenByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.children IS EMPTY ORDER BY c.name ASC")
    List<Category> findActiveLeafCategories();
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.children IS NOT EMPTY ORDER BY c.name ASC")
    List<Category> findActiveParentCategories();
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.name LIKE %:keyword% OR c.description LIKE %:keyword% ORDER BY c.name ASC")
    List<Category> searchActiveCategories(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.level <= :maxLevel ORDER BY c.level ASC, c.sortOrder ASC")
    List<Category> findActiveCategoriesUpToLevel(@Param("maxLevel") Integer maxLevel);
    
    @Query("SELECT COUNT(c) FROM Category c WHERE c.parent.id = :parentId")
    Long countChildrenByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.id IN (SELECT DISTINCT bc.id FROM Book b JOIN b.categories bc)")
    List<Category> findActiveCategoriesWithBooks();
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.id NOT IN (SELECT DISTINCT bc.id FROM Book b JOIN b.categories bc)")
    List<Category> findActiveCategoriesWithoutBooks();
    
    boolean existsByName(String name);
    
    boolean existsByCategoryCode(String categoryCode);
    
    boolean existsByParentId(Long parentId);
}
