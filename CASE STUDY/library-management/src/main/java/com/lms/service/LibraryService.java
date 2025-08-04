package com.lms.service;

import com.lms.model.Book;
import com.lms.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LibraryService {
    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Student> students = new HashMap<>();
    private static final int MAX_BORROW_LIMIT = 3; // Maximum books a student can borrow

    // Add a new book
    public Book addBook(Book book) {
        if (book.getBookId() == null || book.getBookId().isEmpty()) {
            throw new RuntimeException("Book ID cannot be empty");
        }
        if (books.containsKey(book.getBookId())) {
            throw new RuntimeException("Book ID already exists: " + book.getBookId());
        }
        if (book.getTitle() == null || book.getTitle().isEmpty()) {
            throw new RuntimeException("Book title cannot be empty");
        }
        if (book.getTotalCopies() <= 0) {
            throw new RuntimeException("Total copies must be greater than zero");
        }
        book.setAvailableCopies(book.getTotalCopies());
        books.put(book.getBookId(), book);
        return book;
    }

    // Borrow a book
    public void borrowBook(String studentId, String bookId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }
        Book book = books.get(bookId);
        if (book == null) {
            throw new RuntimeException("Book not found with ID: " + bookId);
        }
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("Book is not available for borrowing");
        }
        if (student.getBorrowedBooks().contains(bookId)) {
            throw new RuntimeException("Student has already borrowed this book");
        }
        if (student.getBorrowedBooks().size() >= MAX_BORROW_LIMIT) {
            throw new RuntimeException("Student cannot borrow more than " + MAX_BORROW_LIMIT + " books");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        student.getBorrowedBooks().add(bookId);
    }

    // Return a book
    public void returnBook(String studentId, String bookId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }
        Book book = books.get(bookId);
        if (book == null) {
            throw new RuntimeException("Book not found with ID: " + bookId);
        }
        if (!student.getBorrowedBooks().contains(bookId)) {
            throw new RuntimeException("Student has not borrowed this book");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        student.getBorrowedBooks().remove(bookId);
    }

    // Get all books
    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    // Get student's borrowed books
    public List<Book> getBorrowedBooks(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }
        List<Book> borrowedBooks = new ArrayList<>();
        for (String bookId : student.getBorrowedBooks()) {
            Book book = books.get(bookId);
            if (book != null) {
                borrowedBooks.add(book);
            }
        }
        return borrowedBooks;
    }

    // Add a student
    public Student addStudent(Student student) {
        if (student.getStudentId() == null || student.getStudentId().isEmpty()) {
            throw new RuntimeException("Student ID cannot be empty");
        }
        if (students.containsKey(student.getStudentId())) {
            throw new RuntimeException("Student ID already exists: " + student.getStudentId());
        }
        if (student.getName() == null || student.getName().isEmpty()) {
            throw new RuntimeException("Student name cannot be empty");
        }
        students.put(student.getStudentId(), student);
        return student;
    }

    // Get a student by ID
    public Student getStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }
        return student;
    }

    // Delete a book
    public void deleteBook(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new RuntimeException("Book not found with ID: " + bookId);
        }
        // Check if book is borrowed by any student
        for (Student student : students.values()) {
            if (student.getBorrowedBooks().contains(bookId)) {
                throw new RuntimeException("Cannot delete book with ID: " + bookId + " as it is currently borrowed");
            }
        }
        books.remove(bookId);
    }
}