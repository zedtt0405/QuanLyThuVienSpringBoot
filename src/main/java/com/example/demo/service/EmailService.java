package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendReturnReminderEmail(String toEmail, String userName, String bookTitle, String dueDate) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Nhắc lịch trả sách");
        message.setText(
                "Xin chào " + userName + ",\n\n" +
                        "Đây là email nhắc bạn về lịch trả sách sắp tới.\n" +
                        "Tên sách: " + bookTitle + "\n" +
                        "Hạn trả: " + dueDate + "\n\n" +
                        "Vui lòng sắp xếp thời gian để trả sách đúng hạn.\n" +
                        "Nếu bạn đã trả sách, vui lòng bỏ qua email này.\n\n" +
                        "Trân trọng,\n" +
                        "Thư viện"
        );

        mailSender.send(message);
    }
}