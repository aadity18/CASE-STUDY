package com.lms.controller;

import com.lms.model.Book;
import com.lms.model.Student;
import com.lms.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    // Add a new book
    @PostMapping("/books")
    public ResponseEntity<Book> addBook(@RequestBody Book book) {
        Book addedBook = libraryService.addBook(book);
        return ResponseEntity.ok(addedBook);
    }

    // Borrow a book
    @PostMapping("/students/{studentId}/borrow/{bookId}")
    public ResponseEntity<String> borrowBook(@PathVariable String studentId, @PathVariable String bookId) {
        libraryService.borrowBook(studentId, bookId);
        return ResponseEntity.ok("Book borrowed successfully");
    }

    // Return a book
    @PostMapping("/students/{studentId}/return/{bookId}")
    public ResponseEntity<String> returnBook(@PathVariable String studentId, @PathVariable String bookId) {
        libraryService.returnBook(studentId, bookId);
        return ResponseEntity.ok("Book returned successfully");
    }

    // Get all books
    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> books = libraryService.getAllBooks();
        return ResponseEntity.ok(books);
    }

    // Get student's borrowed books
    @GetMapping("/students/{studentId}/borrowed")
    public ResponseEntity<List<Book>> getBorrowedBooks(@PathVariable String studentId) {
        List<Book> borrowedBooks = libraryService.getBorrowedBooks(studentId);
        return ResponseEntity.ok(borrowedBooks);
    }

    // Add a student
    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        Student addedStudent = libraryService.addStudent(student);
        return ResponseEntity.ok(addedStudent);
    }

    // Get a student by ID
    @GetMapping("/students/{studentId}")
    public ResponseEntity<Student> getStudent(@PathVariable String studentId) {
        Student student = libraryService.getStudent(studentId);
        return ResponseEntity.ok(student);
    }

    // Delete a book
    @DeleteMapping("/books/{bookId}")
    public ResponseEntity<String> deleteBook(@PathVariable String bookId) {
        libraryService.deleteBook(bookId);
        return ResponseEntity.ok("Book deleted successfully");
    }
}