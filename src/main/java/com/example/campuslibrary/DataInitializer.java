package com.example.campuslibrary;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String librarianEmail = "librarian@library.com";

        if (!userRepository.existsByEmail(librarianEmail)) {
            AppUser librarian = new AppUser();
            librarian.setName("Librarian");
            librarian.setEmail(librarianEmail);
            librarian.setPassword(passwordEncoder.encode("librarian123"));
            librarian.setRole(Role.LIBRARIAN);
            userRepository.save(librarian);
        }
    }
}
