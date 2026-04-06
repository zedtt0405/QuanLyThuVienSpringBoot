package com.example.demo.service;

import com.example.demo.model.Borrow;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class BorrowService {

    private static final int FREE_DAYS = 7;
    private static final double FINE_PER_DAY = 5000.0;

    /**
     * Tính số ngày quá hạn và tiền phạt dựa trên hạn trả và ngày hiện tại (hoặc ngày trả nếu đã trả).
     */
    public void calculateOverdue(Borrow borrow) {
        LocalDate dueDate = borrow.getDueDate() != null ? borrow.getDueDate().toLocalDate() : null;
        LocalDate endDate = (borrow.getReturnDate() != null ? borrow.getReturnDate().toLocalDate() : LocalDate.now());

        if (dueDate == null) {
            borrow.setOverdueDays(0);
            borrow.setFineAmount(0.0);
            return;
        }

        long overdue = ChronoUnit.DAYS.between(dueDate, endDate);
        if (overdue > 0) {
            borrow.setOverdueDays((int) overdue);
            borrow.setFineAmount(overdue * FINE_PER_DAY);
        } else {
            borrow.setOverdueDays(0);
            borrow.setFineAmount(0.0);
        }
    }
}
