package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.Borrow;
import com.example.demo.service.BookService;
import com.example.demo.service.CategoryService;
import com.example.demo.repository.BorrowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final String uploadDir = "C:/uploads/img/";

    @Autowired
    private BookService bookService;

    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private CategoryService categoryService;

    // Hiển thị trang thêm sách
    @GetMapping("/books/add")
    public String showAddBookPage(@RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String author,
                                  @RequestParam(defaultValue = "0") int page,
                                  Model model) {
        Pageable pageable = PageRequest.of(page, 5);
        Page<Book> bookPage;

        if (keyword != null && !keyword.isEmpty()) {
            bookPage = bookService.searchByTitle(keyword, pageable);
        } else if (author != null && !author.isEmpty()) {
            bookPage = bookService.searchByAuthor(author, pageable);
        } else {
            bookPage = bookService.getAllBooks(pageable);
        }

        model.addAttribute("books", bookPage);
        model.addAttribute("page", bookPage.getNumber());
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("book", new Book());
        model.addAttribute("keyword", keyword);
        model.addAttribute("author", author);
        model.addAttribute("categories", categoryService.findAll());

        return "admin/books/add_book";
    }

    // Xử lý thêm sách mới
    @PostMapping("/books/add")
    public String addBook(@ModelAttribute Book book,
                          @RequestParam("image") MultipartFile file,
                          Model model) throws IOException {
        if (book.getTitle().isEmpty() || book.getAuthor().isEmpty()) {
            model.addAttribute("error", "Vui lòng nhập đầy đủ thông tin");
            model.addAttribute("categories", categoryService.findAll());
            return "admin/books/add_book";
        }

        if (!file.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String filepath = Paths.get(uploadDir, filename).toString();

            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            file.transferTo(new File(filepath));
            book.setImagePath("/uploads/img/" + filename);
        }

        book.setAvailable(book.getQuantity() > 0);
        bookService.saveBook(book);
        return "redirect:/admin/books/add";
    }

    // Hiển thị trang sửa sách
    @GetMapping("/books/edit")
    public String showEditPage(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String author,
                               @RequestParam(required = false) Long editId,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        Pageable pageable = PageRequest.of(page, 5);
        Page<Book> bookPage;

        if (keyword != null && !keyword.isEmpty()) {
            bookPage = bookService.searchByTitle(keyword, pageable);
        } else if (author != null && !author.isEmpty()) {
            bookPage = bookService.searchByAuthor(author, pageable);
        } else {
            bookPage = bookService.getAllBooks(pageable);
        }

        model.addAttribute("books", bookPage);
        model.addAttribute("page", bookPage.getNumber());
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("author", author);
        model.addAttribute("categories", categoryService.findAll());

        if (editId != null) {
            Book bookToEdit = bookService.getBookById(editId);
            model.addAttribute("book", bookToEdit != null ? bookToEdit : new Book());
        } else {
            model.addAttribute("book", new Book());
        }

        return "admin/books/edit_book";
    }

    // Xử lý cập nhật sách
    @PostMapping("/books/update")
    public String updateBook(@ModelAttribute Book book,
                             @RequestParam("image") MultipartFile file,
                             Model model) throws IOException {
        Book existingBook = bookService.getBookById(book.getId());
        if (existingBook == null) {
            model.addAttribute("error", "Không tìm thấy sách để cập nhật");
            Pageable pageable = PageRequest.of(0, 5);
            Page<Book> booksPage = bookService.getAllBooks(pageable);
            model.addAttribute("books", booksPage);
            model.addAttribute("categories", categoryService.findAll());
            return "admin/books/edit_book";
        }

        if (!file.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String filepath = Paths.get(uploadDir, filename).toString();

            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            file.transferTo(new File(filepath));
            book.setImagePath("/uploads/img/" + filename);
        } else {
            book.setImagePath(existingBook.getImagePath());
        }

        book.setAvailable(book.getQuantity() > 0);
        bookService.saveBook(book);
        return "redirect:/admin/books/edit";
    }

 // Hiển thị trang xóa sách
    @GetMapping("/books/delete")
    public String showDeletePage(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String author,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(value = "errorCode", required = false) String errorCode,
                                 Model model) {
        Pageable pageable = PageRequest.of(page, 5);
        Page<Book> books;

        // Tìm kiếm kết hợp
        books = bookService.searchBooksForDelete(keyword, author, categoryId, pageable);

        model.addAttribute("books", books);
        model.addAttribute("page", books.getNumber());
        model.addAttribute("totalPages", books.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("author", author);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", categoryService.findAll()); // Truyền danh mục xuống view

        // Truyền mã lỗi sang view
        if (errorCode != null) {
            model.addAttribute("errorCode", errorCode);
        }

        return "admin/books/delete_book";
    }

    // Xử lý xóa sách (an toàn, có báo lỗi)
    @GetMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, @RequestParam(value = "page", required = false) Integer page) {
        boolean deleted = bookService.deleteBook(id);
        if (!deleted) {
            if (page != null) {
                return "redirect:/admin/books/delete?page=" + page + "&errorCode=cannotDeleteHasBorrow";
            } else {
                return "redirect:/admin/books/delete?errorCode=cannotDeleteHasBorrow";
            }
        }
        if (page != null) {
            return "redirect:/admin/books/delete?page=" + page;
        }
        return "redirect:/admin/books/delete";
    }

    // Thống kê sách đang mượn và sách quá hạn
    @GetMapping("/statistics")
    public String statistics(Model model) {
        List<Borrow> activeBorrows = borrowRepository.findByReturnDateIsNull();
        List<Borrow> overdueBorrows = activeBorrows.stream()
        		.filter(b -> b.getBorrowDate().toLocalDate().plusDays(7).isBefore(LocalDate.now()))
                .toList();

        model.addAttribute("activeBorrows", activeBorrows);
        model.addAttribute("overdueBorrows", overdueBorrows);
        return "admin/statistics";
    }
}
