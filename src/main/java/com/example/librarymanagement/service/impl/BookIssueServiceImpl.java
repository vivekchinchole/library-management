package com.example.librarymanagement.service.impl;

import com.example.librarymanagement.dto.BookIssueDTO;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.BookIssue;
import com.example.librarymanagement.entity.IssueStatus;
import com.example.librarymanagement.entity.User;
import com.example.librarymanagement.exception.BusinessException;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.repository.BookIssueRepository;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.UserRepository;
import com.example.librarymanagement.service.BookIssueService;
import com.example.librarymanagement.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookIssueServiceImpl implements BookIssueService {

    private final BookIssueRepository bookIssueRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    private static final double FINE_PER_DAY = 2.0;
    private static final int MAX_BOOKS_PER_USER = 5;

    @Override
    public BookIssueDTO issueBook(Long bookId, Long userId, LocalDate issueDate, LocalDate dueDate, String remarks) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("No available copies of this book");
        }

        long activeIssues = bookIssueRepository.countActiveIssuesByUser(userId);
        if (activeIssues >= MAX_BOOKS_PER_USER) {
            throw new BusinessException("User has reached the maximum limit of issued books");
        }

        List<BookIssue> existingIssues = bookIssueRepository.findActiveIssuesByBookAndUser(bookId, userId);
        if (!existingIssues.isEmpty()) {
            throw new BusinessException("User already has an active issue for this book");
        }

        BookIssue bookIssue = new BookIssue();
        bookIssue.setBook(book);
        bookIssue.setUser(user);
        bookIssue.setIssueDate(issueDate);
        bookIssue.setDueDate(dueDate);
        bookIssue.setIssueStatus(IssueStatus.ISSUED);
        bookIssue.setRemarks(remarks);
        bookIssue.setFine(0.0);

        BookIssue savedIssue = bookIssueRepository.save(bookIssue);

        bookService.decrementAvailableCopies(bookId);

        return mapToDTO(savedIssue);
    }

    @Override
    public BookIssueDTO returnBook(Long issueId, LocalDate returnDate, String remarks) {
        BookIssue bookIssue = bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Book issue not found with id: " + issueId));

        if (bookIssue.getIssueStatus() != IssueStatus.ISSUED) {
            throw new BusinessException("Book has already been returned");
        }

        bookIssue.setReturnDate(returnDate);
        bookIssue.setIssueStatus(IssueStatus.SUBMITTED);

        if (returnDate.isAfter(bookIssue.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(bookIssue.getDueDate(), returnDate);
            double fine = daysOverdue * FINE_PER_DAY;
            bookIssue.setFine(fine);
        }

        if (remarks != null && !remarks.isEmpty()) {
            bookIssue.setRemarks(bookIssue.getRemarks() + " | Return: " + remarks);
        }

        BookIssue updatedIssue = bookIssueRepository.save(bookIssue);

        bookService.incrementAvailableCopies(bookIssue.getBook().getId());

        return mapToDTO(updatedIssue);
    }

    @Override
    @Transactional(readOnly = true)
    public BookIssueDTO getBookIssueById(Long id) {
        BookIssue bookIssue = bookIssueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book issue not found with id: " + id));
        return mapToDTO(bookIssue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueDTO> getAllBookIssues() {
        return bookIssueRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueDTO> getBookIssuesByUser(Long userId) {
        return bookIssueRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueDTO> getBookIssuesByBook(Long bookId) {
        return bookIssueRepository.findByBookId(bookId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<BookIssueDTO> getBookIssuesByStatus(IssueStatus status) {
//        return List.of();
//    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueDTO> getBookIssuesByStatus(IssueStatus status) {
        return bookIssueRepository.findByIssueStatus(status).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueDTO> getOverdueBooks() {
        return bookIssueRepository.findOverdueBooks(LocalDate.now()).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double calculateFine(Long issueId) {
        BookIssue bookIssue = bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Book issue not found with id: " + issueId));

        if (bookIssue.getIssueStatus() == IssueStatus.SUBMITTED) {
            return bookIssue.getFine();
        }

        LocalDate currentDate = LocalDate.now();
        if (currentDate.isAfter(bookIssue.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(bookIssue.getDueDate(), currentDate);
            return daysOverdue * FINE_PER_DAY;
        }

        return 0.0;
    }

    @Override
    public void updateFine(Long issueId, Double fine) {
        BookIssue bookIssue = bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Book issue not found with id: " + issueId));
        bookIssue.setFine(fine);
        bookIssueRepository.save(bookIssue);
    }

    private BookIssueDTO mapToDTO(BookIssue bookIssue) {
        BookIssueDTO dto = new BookIssueDTO();
        dto.setId(bookIssue.getId());
        dto.setBookId(bookIssue.getBook().getId());
        dto.setUserId(bookIssue.getUser().getId());
        dto.setBookName(bookIssue.getBook().getBookName());
        dto.setUserName(bookIssue.getUser().getFullName());
        dto.setUserEmail(bookIssue.getUser().getEmail());
        dto.setIsbn(bookIssue.getBook().getIsbn());
        dto.setIssueDate(bookIssue.getIssueDate());
        dto.setDueDate(bookIssue.getDueDate());
        dto.setReturnDate(bookIssue.getReturnDate());
        dto.setIssueStatus(bookIssue.getIssueStatus());
        dto.setFine(bookIssue.getFine());
        dto.setRemarks(bookIssue.getRemarks());
        return dto;
    }
}
