package com.example.librarysystem.controller;

import com.example.librarysystem.dto.MemberDto;
import com.example.librarysystem.entity.MembershipStatus;
import com.example.librarysystem.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/members")
@CrossOrigin(origins = "*")
public class MemberController {
    
    @Autowired
    private MemberService memberService;
    
    // Public - Get all members
    @GetMapping
    public ResponseEntity<List<MemberDto>> getAllMembers() {
        List<MemberDto> members = memberService.getAllMembers();
        return ResponseEntity.ok(members);
    }
    
    // Public - Get member by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getMemberById(@PathVariable Long id, HttpServletRequest request) {
        Optional<MemberDto> member = memberService.getMemberById(id);
        if (member.isPresent()) {
            return ResponseEntity.ok(member.get());
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.NOT_FOUND.value());
            errorResponse.put("error", "Member Not Found");
            errorResponse.put("message", "Member with ID " + id + " does not exist");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    // Public - Get member by member ID
    @GetMapping("/member-id/{memberId}")
    public ResponseEntity<?> getMemberByMemberId(@PathVariable String memberId, HttpServletRequest request) {
        Optional<MemberDto> member = memberService.getMemberByMemberId(memberId);
        if (member.isPresent()) {
            return ResponseEntity.ok(member.get());
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.NOT_FOUND.value());
            errorResponse.put("error", "Member Not Found");
            errorResponse.put("message", "Member with member ID '" + memberId + "' does not exist");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    // Public - Get members by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<MemberDto>> getMembersByStatus(@PathVariable MembershipStatus status) {
        List<MemberDto> members = memberService.getMembersByStatus(status);
        return ResponseEntity.ok(members);
    }
    
    // Public - Get active members
    @GetMapping("/active")
    public ResponseEntity<List<MemberDto>> getActiveMembers() {
        List<MemberDto> members = memberService.getActiveMembers();
        return ResponseEntity.ok(members);
    }
    
    // Public - Get expired members
    @GetMapping("/expired")
    public ResponseEntity<List<MemberDto>> getExpiredMembers() {
        List<MemberDto> members = memberService.getExpiredMembers();
        return ResponseEntity.ok(members);
    }
    
    // Public - Get members at book limit
    @GetMapping("/at-limit")
    public ResponseEntity<List<MemberDto>> getMembersAtBookLimit() {
        List<MemberDto> members = memberService.getMembersAtBookLimit();
        return ResponseEntity.ok(members);
    }
    
    // Public - Get members expiring between dates
    @GetMapping("/expiring")
    public ResponseEntity<List<MemberDto>> getMembersExpiringBetween(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<MemberDto> members = memberService.getMembersExpiringBetween(startDate, endDate);
        return ResponseEntity.ok(members);
    }
    
    // ADMIN, LIBRARIAN - Create new member
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> createMember(@Valid @RequestBody MemberDto memberDto, HttpServletRequest request) {
        try {
            MemberDto createdMember = memberService.createMember(memberDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMember);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Creation Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            errorResponse.put("error", "Internal Server Error");
            errorResponse.put("message", "An unexpected error occurred while creating the member");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Update member
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> updateMember(@PathVariable Long id, @Valid @RequestBody MemberDto memberDto, HttpServletRequest request) {
        try {
            MemberDto updatedMember = memberService.updateMember(id, memberDto);
            return ResponseEntity.ok(updatedMember);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Update Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            errorResponse.put("error", "Internal Server Error");
            errorResponse.put("message", "An unexpected error occurred while updating the member");
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Delete member
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> deleteMember(@PathVariable Long id, HttpServletRequest request) {
        try {
            memberService.deleteMember(id);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("message", "Member deleted successfully");
            successResponse.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(successResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Deletion Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Update member status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> updateMemberStatus(@PathVariable Long id, @RequestParam MembershipStatus status, HttpServletRequest request) {
        try {
            MemberDto memberDto = new MemberDto();
            memberDto.setStatus(status);
            MemberDto updatedMember = memberService.updateMember(id, memberDto);
            return ResponseEntity.ok(updatedMember);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Status Update Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Suspend member
    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> suspendMember(@PathVariable Long id, HttpServletRequest request) {
        try {
            memberService.suspendMember(id);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("message", "Member suspended successfully");
            successResponse.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(successResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Suspension Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // ADMIN, LIBRARIAN - Activate member
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<?> activateMember(@PathVariable Long id, HttpServletRequest request) {
        try {
            memberService.activateMember(id);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("message", "Member activated successfully");
            successResponse.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(successResponse);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "Member Activation Failed");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("path", request.getRequestURI());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // Public - Search members by name
    @GetMapping("/search")
    public ResponseEntity<List<MemberDto>> searchMembersByName(@RequestParam String name) {
        List<MemberDto> members = memberService.searchMembersByName(name);
        return ResponseEntity.ok(members);
    }
}
