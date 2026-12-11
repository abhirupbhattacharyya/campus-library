package com.example.campuslibrary;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final UserRepository userRepository;

    public BorrowService(BookRepository bookRepository,
            BorrowRecordRepository borrowRecordRepository,
            UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.userRepository = userRepository;
    }

    // Returns null if the borrow worked, or a message explaining why it didn't.
    @Transactional
    public String borrow(Long bookId, String studentEmail) {
        AppUser student = userRepository.findByEmail(studentEmail).orElse(null);
        Book book = bookRepository.findById(bookId).orElse(null);
        if (student == null || book == null) {
            return "Book not found.";
        }
        if (borrowRecordRepository
                .findByBookIdAndStudentIdAndReturnedAtIsNull(bookId, student.getId())
                .isPresent()) {
            return "You already have a copy of this book.";
        }
        if (bookRepository.takeOneCopy(bookId) == 0) {
            return "Sorry, all copies are borrowed out.";
        }
        borrowRecordRepository.save(new BorrowRecord(book, student));
        return null;
    }

    // Returns null if the return worked, or a message explaining why it didn't.
    @Transactional
    public String giveBack(Long bookId, String studentEmail) {
        AppUser student = userRepository.findByEmail(studentEmail).orElse(null);
        if (student == null) {
            return "User not found.";
        }
        BorrowRecord record = borrowRecordRepository
                .findByBookIdAndStudentIdAndReturnedAtIsNull(bookId, student.getId())
                .orElse(null);
        if (record == null) {
            return "You don't have this book.";
        }
        record.setReturnedAt(LocalDateTime.now());
        borrowRecordRepository.save(record);
        bookRepository.giveBackOneCopy(bookId);
        return null;
    }
}