package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.BookDTO;
import com.example.librarymanagement.entity.BookStatus;

import java.util.List;

public interface BookService {

    // Create
    BookDTO createBook(BookDTO bookDTO);

    // Update
    BookDTO updateBook(Long id, BookDTO bookDTO);

    // Delete
    void deleteBook(Long id);

    // Get single book
    BookDTO getBookById(Long id);
    BookDTO getBookByIsbn(String isbn);

    // Get all
    List<BookDTO> getAllBooks();

    // Search & filters
    List<BookDTO> searchBooks(String searchTerm);
    List<BookDTO> getBooksByStatus(BookStatus status);
    List<BookDTO> getBooksByAuthor(String author);
    List<BookDTO> getBooksByCategory(String category);
    List<BookDTO> getAvailableBooks();

    // Status & inventory management
    void updateBookStatus(Long id, BookStatus status);
    void incrementAvailableCopies(Long id);
    void decrementAvailableCopies(Long id);
}
