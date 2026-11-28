package com.household.expense_tracker.notification;

import com.household.expense_tracker.event.ExpenseEvent;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender javaMailSender;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public void sendExpenseCreatedNotification(String toEmail, ExpenseEvent event){
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("New Expense Created");
        message.setText(
                "A new expense has been created!\n\n" +
                        "Expense ID: " + event.getExpenseId() + "\n" +
                        "Amount: " + event.getAmount() + "\n" +
                        "Category: " + event.getCategory() + "\n" +
                        "Date: " + event.getOccurredAt() + "\n" +
                        "Description: " + event.getDescription()
        );

        javaMailSender.send(message);
    }

    public void sendExpenseUpdatedNotification(String toEmail, ExpenseEvent event){
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Expense updated");
        message.setText(
                "An expense has been updated!\n\n" +
                        "Expense ID: " + event.getExpenseId() + "\n" +
                        "Amount: " + event.getAmount() + "\n" +
                        "Category: " + event.getCategory() + "\n" +
                        "Date: " + event.getOccurredAt() + "\n" +
                        "Description: " + event.getDescription()
        );

        javaMailSender.send(message);
    }

    public void sendExpenseDeletedNotification(String toEmail, ExpenseEvent event){
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Expense deleted");
        message.setText(
                "An expense has been deleted!\n\n" +
                        "Expense ID: " + event.getExpenseId() + "\n" +
                        "Amount: " + event.getOldAmount() + "\n" +
                        "Category: " + event.getOldCategory() + "\n" +
                        "Date: " + event.getOldDate() + "\n" +
                        "Description: " + event.getOldDescription()
        );

        javaMailSender.send(message);
    }
}
