package com.example.librarymanagement.repository;


import com.example.librarymanagement.entity.BookIssue;
import com.example.librarymanagement.entity.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {

    List<BookIssue> findByUserId(Long userId);

    List<BookIssue> findByBookId(Long bookId);

    List<BookIssue> findByIssueStatus(IssueStatus status);

    @Query("SELECT bi FROM BookIssue bi WHERE bi.user.id = :userId AND bi.issueStatus = :status")
    List<BookIssue> findByUserIdAndStatus(@Param("userId") Long userId,
                                          @Param("status") IssueStatus status);

    @Query("SELECT bi FROM BookIssue bi WHERE bi.dueDate < :currentDate AND bi.issueStatus = 'ISSUED'")
    List<BookIssue> findOverdueBooks(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT bi FROM BookIssue bi WHERE bi.book.id = :bookId AND bi.user.id = :userId AND bi.issueStatus = 'ISSUED'")
    List<BookIssue> findActiveIssuesByBookAndUser(@Param("bookId") Long bookId,
                                                  @Param("userId") Long userId);

    @Query("SELECT COUNT(bi) FROM BookIssue bi WHERE bi.user.id = :userId AND bi.issueStatus = 'ISSUED'")
    long countActiveIssuesByUser(@Param("userId") Long userId);
}
