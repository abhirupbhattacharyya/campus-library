package com.example.campuslibrary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final UserRepository userRepository;
    private final BorrowService borrowService;

    public BookController(BookRepository bookRepository,
            BorrowRecordRepository borrowRecordRepository,
            UserRepository userRepository,
            BorrowService borrowService) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.userRepository = userRepository;
        this.borrowService = borrowService;
    }

    private boolean isLibrarian(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LIBRARIAN"));
    }

    @GetMapping("/books")
    public String listBooks(Model model, Authentication authentication,
            @RequestParam(value = "keyword", required = false) String keyword) {
        List<Book> books;
        if (keyword != null && !keyword.isBlank()) {
            books = bookRepository
                    .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword);
        } else {
            books = bookRepository.findAll();
        }
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);

        if (isLibrarian(authentication)) {
            // for each book: the names of students who currently have it
            Map<Long, List<String>> borrowers = new HashMap<>();
            for (BorrowRecord r : borrowRecordRepository.findByReturnedAtIsNull()) {
                borrowers.computeIfAbsent(r.getBook().getId(), k -> new ArrayList<>())
                        .add(r.getStudent().getName());
            }
            model.addAttribute("borrowers", borrowers);
        } else {
            // for a student: the ids of the books they currently have
            Set<Long> myBookIds = new HashSet<>();
            AppUser me = userRepository.findByEmail(authentication.getName()).orElse(null);
            if (me != null) {
                for (BorrowRecord r : borrowRecordRepository
                        .findByStudentIdAndReturnedAtIsNull(me.getId())) {
                    myBookIds.add(r.getBook().getId());
                }
            }
            model.addAttribute("myBookIds", myBookIds);
        }
        return "book-list";
    }

    @GetMapping("/books/new")
    public String newBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "add-book";
    }

    @PostMapping("/books")
    public String saveBook(@ModelAttribute("book") Book book) {
        int copies = Math.max(book.getTotalCopies(), 1);
        book.setTotalCopies(copies);
        book.setAvailableCopies(copies);
        bookRepository.save(book);
        return "redirect:/books";
    }

    @GetMapping("/books/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) {
            return "redirect:/books";
        }
        model.addAttribute("book", book);
        return "edit-book";
    }

    @PostMapping("/books/{id}")
    public String updateBook(@PathVariable Long id,
            @ModelAttribute("book") Book formData,
            RedirectAttributes redirect) {
        Book existing = bookRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/books";
        }

        int borrowed = existing.getTotalCopies() - existing.getAvailableCopies();
        int newTotal = formData.getTotalCopies();
        int minimum = Math.max(borrowed, 1);
        if (newTotal < minimum) {
            redirect.addFlashAttribute("error",
                    "Total copies can't be less than " + minimum
                    + " (copies currently borrowed, or 1).");
            return "redirect:/books/edit/" + id;
        }

        existing.setTitle(formData.getTitle());
        existing.setAuthor(formData.getAuthor());
        existing.setIsbn(formData.getIsbn());
        existing.setTotalCopies(newTotal);
        existing.setAvailableCopies(newTotal - borrowed);
        bookRepository.save(existing);
        return "redirect:/books";
    }

    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "This book has borrow history and can't be deleted.");
        }
        return "redirect:/books";
    }

    @PostMapping("/borrow/{id}")
    public String borrow(@PathVariable Long id, Authentication authentication,
            RedirectAttributes redirect) {
        String problem = borrowService.borrow(id, authentication.getName());
        if (problem != null) {
            redirect.addFlashAttribute("error", problem);
        } else {
            redirect.addFlashAttribute("success", "Book borrowed.");
        }
        return "redirect:/books";
    }

    @PostMapping("/return/{id}")
    public String giveBack(@PathVariable Long id, Authentication authentication,
            RedirectAttributes redirect) {
        String problem = borrowService.giveBack(id, authentication.getName());
        if (problem != null) {
            redirect.addFlashAttribute("error", problem);
        } else {
            redirect.addFlashAttribute("success", "Book returned.");
        }
        return "redirect:/books";
    }
}