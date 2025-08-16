package com.example.librarysystem.service;

import com.example.librarysystem.dto.MemberDto;
import com.example.librarysystem.entity.Member;
import com.example.librarysystem.entity.MembershipStatus;
import com.example.librarysystem.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MemberService {
    
    @Autowired
    private MemberRepository memberRepository;
    
    public List<MemberDto> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public Optional<MemberDto> getMemberById(Long id) {
        return memberRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<MemberDto> getMemberByMemberId(String memberId) {
        return memberRepository.findByMemberId(memberId)
                .map(this::convertToDto);
    }
    
    public List<MemberDto> getMembersByStatus(MembershipStatus status) {
        return memberRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<MemberDto> getActiveMembers() {
        return memberRepository.findByStatus(MembershipStatus.ACTIVE).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<MemberDto> getExpiredMembers() {
        return memberRepository.findExpiredMembers(LocalDate.now()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public MemberDto createMember(MemberDto memberDto) {
        // Validate required fields
        if (memberDto.getMemberId() == null || memberDto.getMemberId().trim().isEmpty()) {
            throw new RuntimeException("Member ID is required");
        }
        if (memberDto.getFirstName() == null || memberDto.getFirstName().trim().isEmpty()) {
            throw new RuntimeException("First name is required");
        }
        if (memberDto.getLastName() == null || memberDto.getLastName().trim().isEmpty()) {
            throw new RuntimeException("Last name is required");
        }
        if (memberDto.getEmail() == null || memberDto.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        
        // Check for existing member ID and email
        if (memberRepository.existsByMemberId(memberDto.getMemberId())) {
            throw new RuntimeException("Member ID already exists: " + memberDto.getMemberId());
        }
        if (memberRepository.existsByEmail(memberDto.getEmail())) {
            throw new RuntimeException("Email already exists: " + memberDto.getEmail());
        }
        
        // Validate business rules
        if (memberDto.getMaxBooksAllowed() != null && memberDto.getMaxBooksAllowed() < 0) {
            throw new RuntimeException("Max books allowed cannot be negative");
        }
        if (memberDto.getCurrentBooksBorrowed() != null && memberDto.getCurrentBooksBorrowed() < 0) {
            throw new RuntimeException("Current books borrowed cannot be negative");
        }
        if (memberDto.getMaxBooksAllowed() != null && memberDto.getCurrentBooksBorrowed() != null && 
            memberDto.getCurrentBooksBorrowed() > memberDto.getMaxBooksAllowed()) {
            throw new RuntimeException("Current books borrowed cannot exceed maximum books allowed");
        }
        
        try {
            Member member = convertToEntity(memberDto);
            Member savedMember = memberRepository.save(member);
            return convertToDto(savedMember);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create member: " + e.getMessage(), e);
        }
    }
    
    public MemberDto updateMember(Long id, MemberDto memberDto) {
        Optional<Member> existingMember = memberRepository.findById(id);
        if (existingMember.isEmpty()) {
            throw new RuntimeException("Member not found");
        }
        
        Member member = existingMember.get();
        
        // Validate the update request before making changes
        validateMemberUpdate(member, memberDto);
        
        // Update fields only if they are not null (partial update support)
        if (memberDto.getFirstName() != null) {
            member.setFirstName(memberDto.getFirstName());
        }
        if (memberDto.getLastName() != null) {
            member.setLastName(memberDto.getLastName());
        }
        if (memberDto.getEmail() != null) {
            member.setEmail(memberDto.getEmail());
        }
        if (memberDto.getPhoneNumber() != null) {
            member.setPhoneNumber(memberDto.getPhoneNumber());
        }
        if (memberDto.getDateOfBirth() != null) {
            member.setDateOfBirth(memberDto.getDateOfBirth());
        }
        if (memberDto.getAddress() != null) {
            member.setAddress(memberDto.getAddress());
        }
        if (memberDto.getStatus() != null) {
            member.setStatus(memberDto.getStatus());
        }
        if (memberDto.getMembershipStartDate() != null) {
            member.setMembershipStartDate(memberDto.getMembershipStartDate());
        }
        if (memberDto.getMembershipEndDate() != null) {
            member.setMembershipEndDate(memberDto.getMembershipEndDate());
        }
        if (memberDto.getMaxBooksAllowed() != null) {
            member.setMaxBooksAllowed(memberDto.getMaxBooksAllowed());
        }
        if (memberDto.getCurrentBooksBorrowed() != null) {
            member.setCurrentBooksBorrowed(memberDto.getCurrentBooksBorrowed());
        }
        
        // Validate the updated member before saving
        validateMember(member);
        
        try {
            Member savedMember = memberRepository.save(member);
            return convertToDto(savedMember);
        } catch (Exception e) {
            // Log the actual exception for debugging
            System.err.println("Error updating member: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update member: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if the database connection is healthy
     */
    public boolean isDatabaseHealthy() {
        try {
            memberRepository.count();
            return true;
        } catch (Exception e) {
            System.err.println("Database health check failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates member data before saving
     */
    private void validateMember(Member member) {
        if (member.getFirstName() == null || member.getFirstName().trim().isEmpty()) {
            throw new RuntimeException("First name is required");
        }
        if (member.getLastName() == null || member.getLastName().trim().isEmpty()) {
            throw new RuntimeException("Last name is required");
        }
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (member.getMemberId() == null || member.getMemberId().trim().isEmpty()) {
            throw new RuntimeException("Member ID is required");
        }
        if (member.getMaxBooksAllowed() != null && member.getMaxBooksAllowed() < 0) {
            throw new RuntimeException("Max books allowed cannot be negative");
        }
        if (member.getCurrentBooksBorrowed() != null && member.getCurrentBooksBorrowed() < 0) {
            throw new RuntimeException("Current books borrowed cannot be negative");
        }
        if (member.getMaxBooksAllowed() != null && member.getCurrentBooksBorrowed() != null && 
            member.getCurrentBooksBorrowed() > member.getMaxBooksAllowed()) {
            throw new RuntimeException("Current books borrowed cannot exceed maximum books allowed");
        }
        
        // Validate email format
        if (member.getEmail() != null && !member.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("Invalid email format");
        }
        
        // Validate phone number format if provided
        if (member.getPhoneNumber() != null && !member.getPhoneNumber().trim().isEmpty() && 
            !member.getPhoneNumber().matches("^\\+?[1-9]\\d{1,14}$")) {
            throw new RuntimeException("Invalid phone number format");
        }
        
        // Validate dates
        if (member.getMembershipStartDate() != null && member.getMembershipEndDate() != null && 
            member.getMembershipStartDate().isAfter(member.getMembershipEndDate())) {
            throw new RuntimeException("Membership start date cannot be after end date");
        }
        
        if (member.getDateOfBirth() != null && member.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new RuntimeException("Date of birth cannot be in the future");
        }
    }
    
    /**
     * Checks if a member can be updated without violating constraints
     */
    private void validateMemberUpdate(Member existingMember, MemberDto updateDto) {
        // Check email uniqueness if changing
        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(existingMember.getEmail())) {
            if (memberRepository.existsByEmail(updateDto.getEmail())) {
                throw new RuntimeException("Email already exists: " + updateDto.getEmail());
            }
        }
        
        // Check member ID uniqueness if changing
        if (updateDto.getMemberId() != null && !updateDto.getMemberId().equals(existingMember.getMemberId())) {
            if (memberRepository.existsByMemberId(updateDto.getMemberId())) {
                throw new RuntimeException("Member ID already exists: " + updateDto.getMemberId());
            }
        }
        
        // Validate business rules for max books
        if (updateDto.getMaxBooksAllowed() != null) {
            if (updateDto.getMaxBooksAllowed() < 0) {
                throw new RuntimeException("Max books allowed cannot be negative");
            }
            int currentBorrowed = existingMember.getCurrentBooksBorrowed() != null ? existingMember.getCurrentBooksBorrowed() : 0;
            if (updateDto.getMaxBooksAllowed() < currentBorrowed) {
                throw new RuntimeException("Max books allowed cannot be less than current books borrowed (" + currentBorrowed + ")");
            }
        }
        
        // Validate current books borrowed
        if (updateDto.getCurrentBooksBorrowed() != null) {
            if (updateDto.getCurrentBooksBorrowed() < 0) {
                throw new RuntimeException("Current books borrowed cannot be negative");
            }
            int maxAllowed = updateDto.getMaxBooksAllowed() != null ? updateDto.getMaxBooksAllowed() : 
                           (existingMember.getMaxBooksAllowed() != null ? existingMember.getMaxBooksAllowed() : 5);
            if (updateDto.getCurrentBooksBorrowed() > maxAllowed) {
                throw new RuntimeException("Current books borrowed cannot exceed maximum books allowed (" + maxAllowed + ")");
            }
        }
    }
    
    public void deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new RuntimeException("Member not found");
        }
        memberRepository.deleteById(id);
    }
    
    public void suspendMember(Long id) {
        Optional<Member> member = memberRepository.findById(id);
        if (member.isPresent()) {
            member.get().setStatus(MembershipStatus.SUSPENDED);
            memberRepository.save(member.get());
        }
    }
    
    public void activateMember(Long id) {
        Optional<Member> member = memberRepository.findById(id);
        if (member.isPresent()) {
            member.get().setStatus(MembershipStatus.ACTIVE);
            memberRepository.save(member.get());
        }
    }
    
    public void updateCurrentBooksBorrowed(Long memberId, int change) {
        Optional<Member> member = memberRepository.findById(memberId);
        if (member.isPresent()) {
            Member m = member.get();
            int newCurrentBooks = m.getCurrentBooksBorrowed() + change;
            
            // Validate that current books borrowed cannot go below 0
            if (newCurrentBooks < 0) {
                throw new RuntimeException("Cannot reduce current books borrowed below 0");
            }
            
            // Validate that current books borrowed cannot exceed max books allowed
            if (newCurrentBooks > m.getMaxBooksAllowed()) {
                throw new RuntimeException("Current books borrowed cannot exceed maximum books allowed");
            }
            
            m.setCurrentBooksBorrowed(newCurrentBooks);
            memberRepository.save(m);
        }
    }
    
    public List<MemberDto> searchMembersByName(String name) {
        return memberRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<MemberDto> getMembersAtBookLimit() {
        return memberRepository.findMembersAtBookLimit().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<MemberDto> getMembersExpiringBetween(LocalDate startDate, LocalDate endDate) {
        return memberRepository.findMembersExpiringBetween(startDate, endDate).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private MemberDto convertToDto(Member member) {
        MemberDto dto = new MemberDto();
        dto.setId(member.getId());
        dto.setMemberId(member.getMemberId());
        dto.setFirstName(member.getFirstName());
        dto.setLastName(member.getLastName());
        dto.setEmail(member.getEmail());
        dto.setPhoneNumber(member.getPhoneNumber());
        dto.setDateOfBirth(member.getDateOfBirth());
        dto.setAddress(member.getAddress());
        dto.setStatus(member.getStatus());
        dto.setMembershipStartDate(member.getMembershipStartDate());
        dto.setMembershipEndDate(member.getMembershipEndDate());
        dto.setMaxBooksAllowed(member.getMaxBooksAllowed());
        dto.setCurrentBooksBorrowed(member.getCurrentBooksBorrowed());
        return dto;
    }
    
    private Member convertToEntity(MemberDto dto) {
        Member member = new Member();
        member.setMemberId(dto.getMemberId());
        member.setFirstName(dto.getFirstName());
        member.setLastName(dto.getLastName());
        member.setEmail(dto.getEmail());
        member.setPhoneNumber(dto.getPhoneNumber());
        member.setDateOfBirth(dto.getDateOfBirth());
        member.setAddress(dto.getAddress());
        member.setStatus(dto.getStatus() != null ? dto.getStatus() : MembershipStatus.ACTIVE);
        member.setMembershipStartDate(dto.getMembershipStartDate() != null ? dto.getMembershipStartDate() : LocalDate.now());
        member.setMembershipEndDate(dto.getMembershipEndDate());
        member.setMaxBooksAllowed(dto.getMaxBooksAllowed() != null ? dto.getMaxBooksAllowed() : 5);
        member.setCurrentBooksBorrowed(dto.getCurrentBooksBorrowed() != null ? dto.getCurrentBooksBorrowed() : 0);
        return member;
    }
}
