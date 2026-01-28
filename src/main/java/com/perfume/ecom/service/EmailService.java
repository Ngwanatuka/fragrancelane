package com.perfume.ecom.service;

import com.perfume.ecom.entity.Order;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendOrderConfirmation(String to, Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Order Confirmation - Order #" + order.getId());

            String htmlContent = buildOrderEmail(order);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            // Log error, don't throw to avoid failing the response
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    public void sendPasswordResetEmail(String to, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Reset Your Password - Fragrance Lane");

            String link = frontendUrl + "/reset-password.html?token=" + token;
            String htmlContent = "<p>You requested to reset your password.</p>" +
                    "<p>Click the link below to reset it:</p>" +
                    "<a href=\"" + link + "\">Reset Password</a>" +
                    "<p>If you didn't request this, ignore this email.</p>";

            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Password reset email sent to " + to);
        } catch (MessagingException e) {
            System.err.println("Failed to send password reset email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String buildOrderEmail(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h1>Thank you for your order!</h1>");
        sb.append("<p>Your order ID is: <strong>").append(order.getId()).append("</strong></p>");
        sb.append("<p>Total Amount: $").append(order.getTotalAmount()).append("</p>");
        sb.append("<h2>Items:</h2><ul>");

        order.getItems().forEach(item -> {
            sb.append("<li>")
                    .append(item.getProduct().getName())
                    .append(" x ").append(item.getQuantity())
                    .append(" - $").append(item.getPriceAtPurchase())
                    .append("</li>");
        });

        sb.append("</ul>");
        sb.append("<p>We will notify you when your order ships.</p>");
        return sb.toString();
    }
}
