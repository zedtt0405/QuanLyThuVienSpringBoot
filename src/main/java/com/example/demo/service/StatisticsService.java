package com.example.demo.service;

import com.example.demo.dto.TopBorrowerDTO;
import com.example.demo.model.Book;
import com.example.demo.model.Borrow;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class StatisticsService {

    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private BookRepository bookRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Đếm số sách mượn trong ngày hôm nay (từ 00:00 đến 23:59:59)
     */
    public long getTodayBorrowCount() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(23, 59, 59);
        return borrowRepository.countByBorrowDateBetween(startOfDay, endOfDay);
    }

    /**
     * Đếm số sách mượn trong tuần hiện tại (Thứ 2 - Chủ nhật)
     */
    public long getWeekBorrowCount() {
        LocalDateTime startOfWeek = LocalDateTime.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDateTime endOfWeek = LocalDateTime.now().with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
        return borrowRepository.countByBorrowDateBetween(startOfWeek, endOfWeek);
    }

    /**
     * Đếm số sách mượn trong tháng hiện tại
     */
    public long getMonthBorrowCount() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfMonth = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = today.withDayOfMonth(today.lengthOfMonth()).atTime(23, 59, 59);
        return borrowRepository.countByBorrowDateBetween(startOfMonth, endOfMonth);
    }

    /**
     * Lấy danh sách các Borrow quá hạn (dueDate trước hiện tại) mà chưa trả (returnDate is null)
     */
    public List<Borrow> getOverdueBorrows() {
        return borrowRepository.findByDueDateBeforeAndReturnDateIsNull(LocalDateTime.now());
    }

    /**
     * Lấy người mượn nhiều nhất (top 1)
     */
    public TopBorrowerDTO getTopBorrower() {
        String jpql = "SELECT u.username, COUNT(b.id) AS total FROM Borrow b JOIN b.user u GROUP BY u.username ORDER BY total DESC";
        Query query = entityManager.createQuery(jpql);
        query.setMaxResults(1);

        List<Object[]> result = query.getResultList();
        if (!result.isEmpty()) {
            Object[] row = result.get(0);
            return new TopBorrowerDTO((String) row[0], ((Long) row[1]).intValue());
        }
        return null;
    }

    /**
     * Lấy trang sách còn trong kho (quantity > 0)
     */
    public Page<Book> getAvailableBooks(Pageable pageable) {
        return bookRepository.findByQuantityGreaterThan(0, pageable);
    }

    /**
     * Lấy tất cả sách còn trong kho (dùng cho mục đích khác nếu cần)
     */
    public List<Book> getAvailableBooks() {
        return bookRepository.findBooksInStock();
    }

    /**
     * Lấy danh sách sách đang được mượn (chưa trả)
     */
    public List<Borrow> getBorrowedBooks() {
        return borrowRepository.findByReturnDateIsNull();
    }

    /**
     * Tổng số lượng sách có thể cho mượn (cộng quantity các sách)
     */
    public long getTotalAvailableQuantity() {
        return bookRepository.findAll().stream()
                .mapToLong(Book::getQuantity)
                .sum();
    }

    /**
     * Tổng số lượng sách đang được mượn (chưa trả)
     */
    public long getTotalBorrowedQuantity() {
        return borrowRepository.findByReturnDateIsNull().stream()
                .mapToLong(Borrow::getAmount)
                .sum();
    }

    /**
     * Lấy danh sách mượn hiện tại (chưa trả) theo phân trang
     */
    public Page<Borrow> getCurrentBorrows(Pageable pageable) {
        return borrowRepository.findByReturnDateIsNull(pageable);
    }
}
