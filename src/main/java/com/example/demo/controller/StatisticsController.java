package com.example.demo.controller;

import com.example.demo.dto.TopBorrowerDTO;
import com.example.demo.model.Borrow;
import com.example.demo.model.Book;
import com.example.demo.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
@RequestMapping("/admin/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    // Trang trạng thái sách: hiển thị sách có thể mượn, sách đang mượn, tổng số lượng sẵn có
    @GetMapping("/status")
    public String statusPage(Model model,
                             @RequestParam(defaultValue = "0") int page) {

        int pageSize = 6;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Book> bookPage = statisticsService.getAvailableBooks(pageable); // Lấy sách có thể cho mượn phân trang

        // Tính tổng số lượng sách sẵn có trong trang hiện tại
        int totalAvailableQuantity = bookPage.stream()
                .mapToInt(Book::getQuantity)
                .sum();

        List<Borrow> borrowedBooks = statisticsService.getBorrowedBooks(); // Lấy danh sách sách đang được mượn

        model.addAttribute("bookPage", bookPage);
        model.addAttribute("borrowedBooks", borrowedBooks);
        model.addAttribute("totalAvailableQuantity", totalAvailableQuantity);

        return "admin/statistics/status";
    }

    // Trang báo cáo thống kê: hiển thị số sách mượn hôm nay, tuần, tháng; danh sách sách quá hạn; top người mượn nhiều; danh sách người mượn phân trang
    @GetMapping("/report")
    public String reportPage(@RequestParam(defaultValue = "0") int page, Model model) {
        int pageSize = 5;
        Pageable pageable = PageRequest.of(page, pageSize);

        model.addAttribute("todayCount", statisticsService.getTodayBorrowCount()); // Số sách mượn hôm nay
        model.addAttribute("weekCount", statisticsService.getWeekBorrowCount());   // Số sách mượn trong tuần
        model.addAttribute("monthCount", statisticsService.getMonthBorrowCount()); // Số sách mượn trong tháng

        List<Borrow> overdueList = statisticsService.getOverdueBorrows(); // Danh sách sách quá hạn

        LocalDate today = LocalDate.now();

        // Tính số ngày trễ cho từng Borrower trong danh sách
        for (Borrow b : overdueList) {
            if (b.getDueDate() != null) {
                long daysLate = ChronoUnit.DAYS.between(b.getDueDate().toLocalDate(), today);
                b.setOverdueDays((int) Math.max(daysLate, 0)); // tránh số âm
            } else {
                b.setOverdueDays(0);
            }
        }

        model.addAttribute("overdueList", overdueList);
        model.addAttribute("today", today); // truyền ngày hiện tại cho template nếu cần

        TopBorrowerDTO topBorrower = statisticsService.getTopBorrower(); // Người mượn nhiều nhất
        model.addAttribute("topBorrower", topBorrower);

        Page<Borrow> borrowersPage = statisticsService.getCurrentBorrows(pageable); // Danh sách người mượn hiện tại phân trang
        model.addAttribute("borrowersPage", borrowersPage);

        return "admin/statistics/report";
    }
}
