package com.example.demo.scheduler;

import com.example.demo.model.Borrow;
import com.example.demo.repository.BorrowRepository;
import com.example.demo.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BorrowReminderScheduler {

    @Autowired
    private BorrowRepository borrowRecordRepository;

    @Autowired
    private EmailService emailService;

    @Scheduled(cron = "${app.cron.reminder}")
    @Transactional
    public void sendReminderEmails() {
        LocalDateTime reminderDate = LocalDateTime.now().plusHours(12);


        List<Borrow> records =
                borrowRecordRepository.findByDueDate(reminderDate);
        System.out.println("[CRON] Tim thay " + records.size() + " record");

        for (Borrow record : records) {
            try {
                emailService.sendReturnReminderEmail(
                        record.getUser().getEmail(),
                        record.getUser().getUsername(),
                        record.getBook().getTitle(),
                        record.getDueDate().toString()
                );

                borrowRecordRepository.save(record);

                System.out.println("[CRON] Da gui mail nhac han cho: " + record.getUser().getEmail());
            } catch (Exception e) {
                System.out.println("[CRON] Gui mail that bai cho: " + record.getUser().getEmail());
                System.out.println(e.getMessage());
            }
        }
    }
}
