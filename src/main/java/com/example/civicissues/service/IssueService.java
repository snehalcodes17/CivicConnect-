package com.example.civicissues.service;

import com.example.civicissues.model.Issue;
import com.example.civicissues.model.IssueCategory;
import com.example.civicissues.model.IssueStatus;
import com.example.civicissues.repository.IssueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class IssueService {

    @Autowired
    private IssueRepository issueRepository;

    public Issue createIssue(Issue issue) {
        return issueRepository.save(issue);
    }

    public List<Issue> getAllIssues() {
        return issueRepository.findAll();
    }

    public List<Issue> getIssuesByCategory(IssueCategory category) {
        return issueRepository.findByCategory(category);
    }

    public List<Issue> getIssuesByStatus(IssueStatus status) {
        return issueRepository.findByStatus(status);
    }

    public Optional<Issue> getIssueById(String id) {
        return issueRepository.findById(id);
    }

    public Issue updateIssueStatus(String id, IssueStatus status) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found with id " + id));
        issue.setStatus(status);
        return issueRepository.save(issue);
    }

    public Issue upvoteIssue(String id, String userId) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found with id " + id));
        
        if (!issue.getUpvotedByUsers().contains(userId)) {
            issue.getUpvotedByUsers().add(userId);
            issue.setUpvotes(issue.getUpvotes() + 1);
            return issueRepository.save(issue);
        }
        return issue;
    }

    public Issue addPhotoToIssue(String id, String photoUrl) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found with id " + id));
        issue.getPhotoUrls().add(photoUrl);
        return issueRepository.save(issue);
    }
}
