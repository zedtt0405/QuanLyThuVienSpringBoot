package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // Tìm user theo tên đăng nhập (dùng cho đăng nhập)
    User findByUsername(String username);

    // Lấy danh sách user theo vai trò
    List<User> findByRole(String role);
}
