package com.example.civicissues.controller;

import com.example.civicissues.model.Issue;
import com.example.civicissues.model.IssueCategory;
import com.example.civicissues.model.IssueStatus;
import com.example.civicissues.payload.response.MessageResponse;
import com.example.civicissues.security.services.UserDetailsImpl;
import com.example.civicissues.service.FileStorageService;
import com.example.civicissues.service.IssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/issues")
public class IssueController {

    @Autowired
    private IssueService issueService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping
    public ResponseEntity<List<Issue>> getAllIssues(
            @RequestParam(required = false) IssueCategory category,
            @RequestParam(required = false) IssueStatus status) {
        
        List<Issue> issues;
        if (category != null) {
            issues = issueService.getIssuesByCategory(category);
        } else if (status != null) {
            issues = issueService.getIssuesByStatus(status);
        } else {
            issues = issueService.getAllIssues();
        }
        return ResponseEntity.ok(issues);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Issue> getIssueById(@PathVariable String id) {
        Optional<Issue> issue = issueService.getIssueById(id);
        return issue.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('CITIZEN') or hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<Issue> createIssue(@RequestBody Issue issue, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        issue.setReporterId(userDetails.getId());
        Issue createdIssue = issueService.createIssue(issue);
        return ResponseEntity.ok(createdIssue);
    }

    @PostMapping("/{id}/upload-photo")
    @PreAuthorize("hasRole('CITIZEN') or hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadIssuePhoto(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        String fileName = fileStorageService.storeFile(file);

        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(fileName)
                .toUriString();

        Issue updatedIssue = issueService.addPhotoToIssue(id, fileDownloadUri);
        return ResponseEntity.ok(updatedIssue);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<Issue> updateIssueStatus(
            @PathVariable String id, 
            @RequestParam IssueStatus status) {
        Issue updatedIssue = issueService.updateIssueStatus(id, status);
        return ResponseEntity.ok(updatedIssue);
    }

    @PostMapping("/{id}/upvote")
    @PreAuthorize("hasRole('CITIZEN') or hasRole('OFFICIAL') or hasRole('ADMIN')")
    public ResponseEntity<Issue> upvoteIssue(@PathVariable String id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Issue updatedIssue = issueService.upvoteIssue(id, userDetails.getId());
        return ResponseEntity.ok(updatedIssue);
    }
}
