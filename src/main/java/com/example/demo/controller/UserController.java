package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.Borrow;
import com.example.demo.model.User;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.BorrowService;

import com.example.demo.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class UserController {

    @Autowired private BookRepository bookRepository;
    @Autowired private BorrowRepository borrowRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private BorrowService borrowService;
    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String redirectRoot() {
        return "redirect:/signin";
    }

    @GetMapping("/borrow")
    public String searchBooks(@RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              Model model,
                              @AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam(value = "message", required = false) String message,
                              @RequestParam(value = "error", required = false) String error) {

        if (userDetails == null) return "redirect:/signin";

        int pageSize = 8; // Số dòng mỗi trang

        Pageable pageable = PageRequest.of(page, pageSize);
        Page<Book> bookPage;

        if (keyword != null) {
            keyword = keyword.trim();
            if (!keyword.isEmpty()) {
                bookPage = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword, pageable);
                if (bookPage.isEmpty()) {
                    model.addAttribute("notFound", true);
                }
            } else {
                bookPage = bookRepository.findAll(pageable);
            }
        } else {
            bookPage = bookRepository.findAll(pageable);
        }

        model.addAttribute("books", bookPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());

        User user = userRepository.findByUsername(userDetails.getUsername());
        List<Borrow> borrowedBooks = borrowRepository.findByUserAndReturnDateIsNull(user);
        model.addAttribute("borrowedBooks", borrowedBooks);

        if (message != null && !message.trim().isEmpty()) {
            model.addAttribute("message", message);
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        return "user/borrow";
    }

    @PostMapping("/borrow/{bookId}")
    public String borrowBook(@PathVariable Long bookId,
                             @RequestParam int days,
                             @RequestParam int amount,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            return "redirect:/signin";
        }

        if (days <= 0 || amount <= 0) {
            redirectAttributes.addFlashAttribute("error", "Số ngày mượn và số lượng phải lớn hơn 0.");
            return "redirect:/borrow";
        }

        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) {
            redirectAttributes.addFlashAttribute("error", "Sách không tồn tại.");
            return "redirect:/borrow";
        }

        if (book.getQuantity() < amount) {
            redirectAttributes.addFlashAttribute("error", "Số lượng sách không đủ để mượn.");
            return "redirect:/borrow";
        }

        try {
            User user = userRepository.findByUsername(userDetails.getUsername());

            Borrow borrow = new Borrow();
            borrow.setUser(user);
            borrow.setBook(book);

            // --- Sửa tại đây ---
            LocalDateTime borrowDate = LocalDateTime.now();
            borrow.setBorrowDate(borrowDate);
            borrow.setDueDate(borrowDate.plusDays(days));
            // --- hết phần sửa ---

            borrow.setAmount(amount);

            borrowRepository.save(borrow);

            book.setQuantity(book.getQuantity() - amount);
            book.setAvailable(book.getQuantity() > 0);
            bookRepository.save(book);

            redirectAttributes.addFlashAttribute("message", "Mượn sách thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi mượn sách: " + e.getMessage());
        }

        return "redirect:/borrow";
    }

    @PostMapping("/return/{borrowId}")
    public String returnBook(@PathVariable Long borrowId,
                             RedirectAttributes redirectAttributes) {

        Borrow borrow = borrowRepository.findById(borrowId).orElse(null);
        if (borrow == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy phiếu mượn.");
            return "redirect:/return";
        }
        if (borrow.getReturnDate() != null) {
            redirectAttributes.addFlashAttribute("error", "Sách đã được trả trước đó.");
            return "redirect:/return";
        }

        borrow.setReturnDate(LocalDateTime.now());
        borrowService.calculateOverdue(borrow);
        borrowRepository.save(borrow);

        Book book = borrow.getBook();
        if (book != null) {
            int newQuantity = book.getQuantity() + borrow.getAmount();
            book.setQuantity(newQuantity);
            book.setAvailable(newQuantity > 0);
            bookRepository.save(book);
        }

        redirectAttributes.addFlashAttribute("returnMessage", "Bạn đã trả sách thành công!");
        return "redirect:/return";
    }

    @GetMapping("/return")
    public String returnPage(@RequestParam(value = "success", required = false) Boolean success,
                             Model model,
                             @AuthenticationPrincipal UserDetails userDetails,
                             @ModelAttribute("returnMessage") String returnMessage,
                             @ModelAttribute("error") String error) {
        if (userDetails == null) {
            return "redirect:/signin";
        }

        User user = userRepository.findByUsername(userDetails.getUsername());

        List<Borrow> borrowed = borrowRepository.findByUserAndReturnDateIsNull(user);
        List<Borrow> returned = borrowRepository.findByUserAndReturnDateIsNotNull(user);

        model.addAttribute("borrowed", borrowed);
        model.addAttribute("returned", returned);

        if (Boolean.TRUE.equals(success)) {
            model.addAttribute("returnMessage", "Bạn đã trả sách thành công!");
        }
        if (returnMessage != null && !returnMessage.trim().isEmpty()) {
            model.addAttribute("returnMessage", returnMessage);
        }
        if (error != null && !error.trim().isEmpty()) {
            model.addAttribute("error", error);
        }

        return "user/return";
    }

    @GetMapping("/contact")
    public String contact() {
        return "user/contact";
    }

    // API test gửi nhắc hạn trả sách
    @PostMapping("/reminder")
    public ResponseEntity<String> sendReminder(
            @RequestParam String toEmail,
            @RequestParam String userName,
            @RequestParam String bookTitle,
            @RequestParam String dueDate
    ) {
        emailService.sendReturnReminderEmail(toEmail, userName, bookTitle, dueDate);
        return ResponseEntity.ok("Đã gửi email nhắc trả sách!");
    }
}
