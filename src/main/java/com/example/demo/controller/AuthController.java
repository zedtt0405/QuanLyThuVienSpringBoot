package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
    @PostMapping("/signin")
    public String processLogin(@ModelAttribute("user") User loginUser, Model model) {
        User user = userRepository.findByUsername(loginUser.getUsername());
        if (user != null && passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            // Gắn session hoặc redirect theo quyền
            return "redirect:/home";
        } else {
            model.addAttribute("error", "Tài khoản hoặc mật khẩu không đúng.");
            return "signin";
        }
    }


    @GetMapping("/signin")
    public String login() {
        return "signin";
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String processSignup(@ModelAttribute("user") User user, Model model) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại.");
            return "signup";
        }

        // Gán vai trò mặc định
        user.setRole("ROLE_USER");
        user.setEmail(user.getEmail());

        // Mã hóa mật khẩu
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Lưu vào DB
        userRepository.save(user);

        model.addAttribute("message", "Đăng ký thành công! Mời bạn đăng nhập.");
        return "signin";
    }
}