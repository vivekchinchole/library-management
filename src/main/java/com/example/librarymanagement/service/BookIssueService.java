package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.BookIssueDTO;
import com.example.librarymanagement.entity.IssueStatus;

import java.time.LocalDate;
import java.util.List;

public interface BookIssueService {

    BookIssueDTO issueBook(Long bookId, Long userId, LocalDate issueDate, LocalDate dueDate, String remarks);

    BookIssueDTO returnBook(Long issueId, LocalDate returnDate, String remarks);

    BookIssueDTO getBookIssueById(Long id);

    List<BookIssueDTO> getAllBookIssues();

    List<BookIssueDTO> getBookIssuesByUser(Long userId);

    List<BookIssueDTO> getBookIssuesByBook(Long bookId);

    List<BookIssueDTO> getBookIssuesByStatus(IssueStatus status);

    List<BookIssueDTO> getOverdueBooks();

    Double calculateFine(Long issueId);

    void updateFine(Long issueId, Double fine);
}
