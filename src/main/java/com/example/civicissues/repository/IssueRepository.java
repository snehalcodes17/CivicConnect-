package com.example.civicissues.repository;

import com.example.civicissues.model.Issue;
import com.example.civicissues.model.IssueCategory;
import com.example.civicissues.model.IssueStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IssueRepository extends MongoRepository<Issue, String> {
    List<Issue> findByStatus(IssueStatus status);
    List<Issue> findByCategory(IssueCategory category);
    List<Issue> findByReporterId(String reporterId);
}
