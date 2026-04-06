package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.Category;
import com.example.demo.service.BookService;
import com.example.demo.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private BookService bookService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/home")
    public String home(Authentication authentication,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(value = "categoryId", required = false) Long categoryId,
                       Model model) {

        Pageable pageable = PageRequest.of(page, 6);
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("categoryId", categoryId); // dùng chung cho cả 2 view

        Page<Book> books;
        if (categoryId != null && categoryId != 0) {
            Category selectedCategory = categoryService.findById(categoryId).orElse(null);
            if (selectedCategory != null) {
                books = bookService.findByCategory(selectedCategory, pageable);
            } else {
                books = bookService.getBooksPage(pageable);
            }
        } else {
            books = bookService.getBooksPage(pageable);
        }
        model.addAttribute("books", books);

        // Xác định trả về giao diện nào
        if (authentication != null) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                if (authority.getAuthority().equals("ROLE_ADMIN")) {
                    return "admin/home_ad";
                }
            }
        }
        return "user/home";
    }
}
