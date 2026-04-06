package com.example.demo.repository;

import com.example.demo.model.Borrow;
import com.example.demo.model.User;
import com.example.demo.dto.TopBorrowerDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    // Sách đang mượn và đã trả của người dùng
    List<Borrow> findByUserAndReturnDateIsNull(User user);

    List<Borrow> findByUserAndReturnDateIsNotNull(User user);

    // Tất cả sách chưa trả
    List<Borrow> findByReturnDateIsNull();

    // Đếm sách mượn theo khoảng ngày (tuần, tháng)
    long countByBorrowDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Sách quá hạn
    List<Borrow> findByReturnDateIsNullAndDueDateBefore(LocalDateTime now);

    List<Borrow> findByDueDateBeforeAndReturnDateIsNull(LocalDateTime now);

    // Sinh viên mượn nhiều sách nhất (top N theo pageable)
    @Query("SELECT new com.example.demo.dto.TopBorrowerDTO(b.user.username, COUNT(b)) " +
           "FROM Borrow b GROUP BY b.user.username ORDER BY COUNT(b) DESC")
    List<TopBorrowerDTO> findTopBorrower(Pageable pageable);

    // Tổng số lượng sách đang được mượn (chưa trả)
    @Query("SELECT SUM(b.amount) FROM Borrow b WHERE b.returnDate IS NULL")
    Long getTotalBorrowedAmount();

    // Phân trang danh sách phiếu mượn chưa trả
    Page<Borrow> findByReturnDateIsNull(Pageable pageable);

    // Kiểm tra có borrow liên kết với book không
    boolean existsByBookId(Long bookId);

    // ✅ Xóa tất cả borrow liên quan đến user
    void deleteAllByUserId(Long userId);

    List<Borrow> findByDueDate(LocalDateTime dueDate);
}
