package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.BorrowRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class UserManagementController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BorrowRepository borrowRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Hiển thị danh sách tài khoản USER
    @GetMapping("/user")
    public String manageUsers(Model model) {
        List<User> users = userRepository.findByRole("ROLE_USER");
        model.addAttribute("users", users);
        return "admin/user";
    }

    // Cập nhật tài khoản
    @PostMapping("/user/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @RequestParam String username,
                             @RequestParam(required = false) String password) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && "ROLE_USER".equals(user.getRole())) {
            user.setUsername(username);
            if (password != null && !password.isBlank()) {
                user.setPassword(passwordEncoder.encode(password));
            }
            userRepository.save(user);
        }
        return "redirect:/admin/user";
    }
    @Transactional
    // Xoá tài khoản
    @PostMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && "ROLE_USER".equals(user.getRole())) {
            // Xoá các dữ liệu liên quan
            borrowRepository.deleteAllByUserId(id);

            // Xoá user
            userRepository.delete(user);
        }
        return "redirect:/admin/user";
    }
}
