package com.example.demo;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class QuanLyThuVienSpringBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuanLyThuVienSpringBootApplication.class, args);
    }

    // Tạo tài khoản admin mặc định
    @Bean
    public CommandLineRunner initAdmins(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
            }

            if (userRepository.findByUsername("admin1") == null) {
                User admin1 = new User();
                admin1.setUsername("admin1");
                admin1.setPassword(passwordEncoder.encode("123456"));
                admin1.setRole("ROLE_ADMIN");
                userRepository.save(admin1);
            }
        };
    }
}
