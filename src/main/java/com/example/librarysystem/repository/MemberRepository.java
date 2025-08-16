package com.example.librarysystem.repository;

import com.example.librarysystem.entity.Member;
import com.example.librarysystem.entity.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    
    Optional<Member> findByMemberId(String memberId);
    
    Optional<Member> findByEmail(String email);
    
    boolean existsByMemberId(String memberId);
    
    boolean existsByEmail(String email);
    
    List<Member> findByStatus(MembershipStatus status);
    
    @Query("SELECT m FROM Member m WHERE m.membershipEndDate <= :date")
    List<Member> findExpiredMembers(@Param("date") LocalDate date);
    
    @Query("SELECT m FROM Member m WHERE m.firstName LIKE %:name% OR m.lastName LIKE %:name%")
    List<Member> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT m FROM Member m WHERE m.currentBooksBorrowed >= m.maxBooksAllowed")
    List<Member> findMembersAtBookLimit();
    
    @Query("SELECT m FROM Member m WHERE m.membershipEndDate BETWEEN :startDate AND :endDate")
    List<Member> findMembersExpiringBetween(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
}
