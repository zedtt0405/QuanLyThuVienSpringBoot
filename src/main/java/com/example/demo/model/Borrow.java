package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
public class Borrow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Book book;

    private LocalDateTime borrowDate;

    private LocalDateTime returnDate;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    private Integer amount = 1;

    // Không cần lưu trữ sẵn trong DB
    @Transient
    private Integer overdueDays;

    @Transient
    private Double fineAmount;

    // === GETTERS & SETTERS ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }
    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }
    public void setFineAmount(Double fineAmount) {
        this.fineAmount = fineAmount;
    }

    // Tự động tính số ngày trễ
    public Integer getOverdueDays() {
        if (dueDate == null) return 0;

        LocalDate due = dueDate.toLocalDate();
        LocalDate now = (returnDate != null) ? returnDate.toLocalDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(due, now);
        return (int) Math.max(days, 0);
    }

    // Tự động tính tiền phạt (5000đ/ngày)
    public Double getFineAmount() {
        return getOverdueDays() * 5000.0;
    }
}
