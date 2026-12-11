# 📚 Campus Library

A web-based library management system built with **Spring Boot**, where librarians manage the book catalog and students borrow and return books online.

## ✨ Features

### 👩‍🏫 Librarian
- Add, edit and delete books
- Track multiple copies of each book (free / total)
- See which students have borrowed each book

### 🎓 Student
- Register and log in
- Search books by title or author
- Borrow and return books instantly
- See when all copies of a book are borrowed out

### 🔐 Security
- Separate roles for librarians and students
- Login and logout with Spring Security
- Edit/Delete options hidden from students
- Show/hide password toggle on login and sign-up

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1 |
| Security | Spring Security |
| Database | MySQL + Spring Data JPA (Hibernate) |
| Frontend | Thymeleaf, HTML, CSS |
| Build tool | Maven |

## 🚀 How to Run

### Prerequisites
- Java 21 or newer
- MySQL Server

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/abhirupbhattacharyya/campus-library.git
   cd campus-library
   ```

2. **Create the database** in MySQL
   ```sql
   CREATE DATABASE campus_library_db;
   ```

3. **Add your database login.** Create a file at `src/main/resources/secrets.properties`:
   ```properties
   spring.datasource.username=YOUR_MYSQL_USERNAME
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```
   > This file is listed in `.gitignore`, so your password is never uploaded.

4. **Run the app**
   ```bash
   # Windows
   mvnw.cmd spring-boot:run

   # Mac / Linux
   ./mvnw spring-boot:run
   ```

5. Open **http://localhost:8080** in your browser.

### Demo librarian login
A librarian account is created automatically on first run:
- **Email:** `librarian@library.com`
- **Password:** `librarian123`

Students can create their own account from the sign-up page.

## 📸 Screenshots

| Login | Registration |
|---|---|
| ![Login page](screenshots/login.png) | ![Registration page](screenshots/registration-page.png) |

| Librarian view | Student view |
|---|---|
| ![Librarian catalog](screenshots/librarian-catalog.png) | ![Student catalog](screenshots/student-catalog.png) |

| Add a book | Edit a book |
|---|---|
| ![Add book page](screenshots/add-book.png) | ![Edit book page](screenshots/edit-book-details.png) |

## 👤 Author
- **Abhirup Bhattacharyya**
- BCA student, The Heritage Academy (MAKAUT)
- GitHub: [@abhirupbhattacharyya](https://github.com/abhirupbhattacharyya)