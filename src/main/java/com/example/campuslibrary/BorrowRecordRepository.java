package com.example.campuslibrary;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    // everything currently borrowed (not yet returned), for the librarian's view
    List<BorrowRecord> findByReturnedAtIsNull();

    // the books one student currently has
    List<BorrowRecord> findByStudentIdAndReturnedAtIsNull(Long studentId);

    // does this student currently hold a copy of this book?
    Optional<BorrowRecord> findByBookIdAndStudentIdAndReturnedAtIsNull(Long bookId, Long studentId);
}