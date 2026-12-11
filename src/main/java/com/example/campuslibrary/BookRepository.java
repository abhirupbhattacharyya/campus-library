package com.example.campuslibrary;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title, String author);

    // Takes one copy only if at least one is free. Returns 1 if it worked, 0 if none were left.
    @Modifying
    @Query("update Book b set b.availableCopies = b.availableCopies - 1 "
            + "where b.id = :id and b.availableCopies > 0")
    int takeOneCopy(@Param("id") Long id);

    // Puts one copy back on the shelf.
    @Modifying
    @Query("update Book b set b.availableCopies = b.availableCopies + 1 where b.id = :id")
    int giveBackOneCopy(@Param("id") Long id);
}