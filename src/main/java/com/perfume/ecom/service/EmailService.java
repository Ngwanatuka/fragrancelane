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
    private final com.perfume.ecom.repository.OrderRepository orderRepository;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendOrderConfirmation(String to, Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom("orders@fragrancelane.online", "Fragrance Lane");
            helper.setTo(to);
            helper.setSubject("Order Confirmation - Order #" + order.getId());

            String htmlContent = buildOrderEmail(order);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            // Update email sent flag
            order.setReceiptEmailSent(true);
            orderRepository.save(order);
        } catch (Exception e) {
            // Log error, update email sent flag to false
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();

            order.setReceiptEmailSent(false);
            try {
                orderRepository.save(order);
            } catch (Exception saveErr) {
                System.err.println("Also failed to save email failure status: " + saveErr.getMessage());
            }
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
        } catch (Exception e) {
            System.err.println("Failed to send password reset email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String buildOrderEmail(Order order) {
        // Simple formatter for currency
        java.text.NumberFormat currencyFormatter = java.text.NumberFormat
                .getCurrencyInstance(new java.util.Locale("en", "ZA"));

        java.math.BigDecimal subtotal = java.math.BigDecimal.ZERO;
        StringBuilder itemsHtml = new StringBuilder();

        for (var item : order.getItems()) {
            java.math.BigDecimal itemTotal = item.getPriceAtPurchase()
                    .multiply(java.math.BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(itemTotal);

            String price = currencyFormatter.format(item.getPriceAtPurchase());
            itemsHtml.append("""
                        <tr>
                            <td style="padding: 12px; border-bottom: 1px solid #eee;">%s</td>
                            <td style="padding: 12px; border-bottom: 1px solid #eee;">%d</td>
                            <td style="padding: 12px; border-bottom: 1px solid #eee;">%s</td>
                        </tr>
                    """.formatted(item.getProduct().getName(), item.getQuantity(), price));
        }

        // Correctly derive shipping: total = subtotal - discount + shipping
        java.math.BigDecimal discountAmount = order.getDiscountAmount() != null
                ? order.getDiscountAmount()
                : java.math.BigDecimal.ZERO;
        java.math.BigDecimal deliveryFee = order.getTotalAmount()
                .subtract(subtotal)
                .add(discountAmount); // shipping = total - subtotal + discount

        // Format amounts
        String subtotalStr = currencyFormatter.format(subtotal);
        String deliveryFeeStr = currencyFormatter.format(deliveryFee);
        String totalAmountStr = currencyFormatter.format(order.getTotalAmount());

        // Build optional discount row for the receipt
        String discountRowHtml = "";
        if (discountAmount.compareTo(java.math.BigDecimal.ZERO) > 0) {
            String promoLabel = "BUNDLE15".equals(order.getPromoCode())
                    ? "Bundle Discount (15% off)"
                    : ("LOVE14".equals(order.getPromoCode()) ? "Promo Code (LOVE14)" : "Discount");
            discountRowHtml = """
                                    <tr class="totals-row" style="color: #198754;">
                                        <td colspan="2">%s:</td>
                                        <td>-%s</td>
                                    </tr>
                    """.formatted(promoLabel, currencyFormatter.format(discountAmount));
        }

        String orderDate = order.getCreatedDate() != null
                ? order.getCreatedDate().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))
                : "N/A";

        return """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <style>
                            body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; color: #333; line-height: 1.6; }
                            .container { max-width: 600px; margin: 0 auto; border: 1px solid #ddd; border-radius: 8px; overflow: hidden; }
                            .header { background-color: #f8f8f8; padding: 20px; text-align: center; border-bottom: 1px solid #ddd; }
                            .header h1 { margin: 0; color: #333; font-size: 24px; letter-spacing: 1px; }
                            .content { padding: 30px; }
                            .receipt-details { margin-bottom: 20px; background: #fafafa; padding: 15px; border-radius: 5px; }
                            .receipt-details p { margin: 5px 0; font-size: 14px; }
                            table { width: 100%%; border-collapse: collapse; margin-top: 20px; }
                            th { text-align: left; padding: 12px; background-color: #f4f4f4; font-size: 14px; font-weight: 600; }
                            .totals-row td { padding: 8px 12px; text-align: right; font-size: 14px; }
                            .total { margin-top: 10px; text-align: right; font-size: 18px; font-weight: bold; border-top: 2px solid #333; padding-top: 15px; }
                            .footer { background-color: #f8f8f8; padding: 20px; text-align: center; font-size: 12px; color: #888; border-top: 1px solid #ddd; }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <div class="header">
                                <img src="%s/images/fragrance-lane-logo.png" alt="Fragrance Lane Logo" style="max-height: 80px; margin-bottom: 10px;">
                                <h1>FRAGRANCE LANE</h1>
                                <span style="font-size: 12px; color: #666; text-transform: uppercase; letter-spacing: 2px;">Digital Receipt</span>
                            </div>

                            <div class="content">
                                <p>Dear Customer,</p>
                                <p>Thank you for your purchase. Here is your digital receipt.</p>

                                <div class="receipt-details">
                                    <p><strong>Order ID:</strong> #%s</p>
                                    <p><strong>Date:</strong> %s</p>
                                    <p><strong>Status:</strong> Paid</p>
                                </div>

                                <table>
                                    <thead>
                                        <tr>
                                            <th>Item</th>
                                            <th>Qty</th>
                                            <th>Price</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        %s
                                    </tbody>
                                    <tfoot>
                                        <tr class="totals-row">
                                            <td colspan="2" style="border-top: 2px solid #333; font-weight: bold;">Subtotal:</td>
                                            <td style="border-top: 2px solid #333;">%s</td>
                                        </tr>
                                        %s
                                        <tr class="totals-row">
                                            <td colspan="2">Delivery Fee:</td>
                                            <td>%s</td>
                                        </tr>
                                    </tfoot>
                                </table>

                                <div class="total">
                                    Total: %s
                                </div>

                                <p style="margin-top: 30px; font-size: 14px;">
                                    We hope you enjoy your new scents! Delivery is expected within 5-7 business days.
                                </p>
                            </div>

                            <div class="footer">
                                <p>&copy; 2026 Fragrance Lane. All rights reserved.</p>
                                <p>If you have any questions, please reply to this email.</p>
                            </div>
                        </div>
                    </body>
                    </html>
                """
                .formatted(frontendUrl, order.getId(), orderDate, itemsHtml.toString(),
                        subtotalStr, discountRowHtml, deliveryFeeStr, totalAmountStr);
    }

    @Async
    public void sendNewOrderAdminNotification(Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(fromEmail); // Send to self (admin)
            helper.setSubject("New Order Received - Order #" + order.getId());

            StringBuilder sb = new StringBuilder();
            sb.append("<h1>New Order Received</h1>");
            sb.append("<p>Order ID: <strong>").append(order.getId()).append("</strong></p>");
            sb.append("<p>Customer: ").append(order.getUser().getUsername()).append(" (")
                    .append(order.getUser().getEmail()).append(")</p>");
            sb.append("<p>Total Amount: R").append(order.getTotalAmount()).append("</p>");
            sb.append("<h2>Items:</h2><ul>");

            order.getItems().forEach(item -> {
                sb.append("<li>")
                        .append(item.getProduct().getName())
                        .append(" x ").append(item.getQuantity())
                        .append(" - R").append(item.getPriceAtPurchase())
                        .append("</li>");
            });
            sb.append("</ul>");

            helper.setText(sb.toString(), true);

            mailSender.send(message);
            System.out.println("Admin notification email sent for Order #" + order.getId());
        } catch (Exception e) {
            System.err.println("Failed to send admin notification email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Async
    public void sendContactMessage(String name, String userEmail, String messageText) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(fromEmail); // Send to admin
            helper.setReplyTo(userEmail); // Allow repaying to customer
            helper.setSubject("Contact Us Message from " + name);

            String htmlContent = "<h1>New Contact Message</h1>" +
                    "<p><strong>Name:</strong> " + name + "</p>" +
                    "<p><strong>Email:</strong> " + userEmail + "</p>" +
                    "<p><strong>Message:</strong></p>" +
                    "<p>" + messageText.replace("\n", "<br>") + "</p>";

            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Contact message sent from " + userEmail);
        } catch (Exception e) {
            System.err.println("Failed to send contact message: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @Async
    public void sendReviewRequestEmail(Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom("orders@fragrancelane.online", "Fragrance Lane");
            helper.setTo(order.getUser().getEmail());
            helper.setSubject("How are you loving your new fragrances?");

            StringBuilder itemsHtml = new StringBuilder();
            for (var item : order.getItems()) {
                String productLink = frontendUrl + "/product-detail.html?id=" + item.getProduct().getId();
                itemsHtml.append("""
                    <div style="margin-bottom: 15px; padding: 15px; border: 1px solid #eee; border-radius: 5px; text-align: center;">
                        <p style="font-weight: bold; font-size: 16px; margin: 0 0 10px 0;">%s</p>
                        <a href="%s" style="background-color: #333; color: white; padding: 10px 20px; text-decoration: none; border-radius: 4px; display: inline-block;">Leave a Review</a>
                    </div>
                """.formatted(item.getProduct().getName(), productLink));
            }

            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; color: #333; line-height: 1.6; }
                        .container { max-width: 600px; margin: 0 auto; border: 1px solid #ddd; border-radius: 8px; overflow: hidden; }
                        .header { background-color: #f8f8f8; padding: 20px; text-align: center; border-bottom: 1px solid #ddd; }
                        .header h1 { margin: 0; color: #333; font-size: 24px; letter-spacing: 1px; }
                        .content { padding: 30px; text-align: center; }
                        .footer { background-color: #f8f8f8; padding: 20px; text-align: center; font-size: 12px; color: #888; border-top: 1px solid #ddd; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <img src="%s/images/fragrance-lane-logo.png" alt="Fragrance Lane Logo" style="max-height: 80px; margin-bottom: 10px;">
                            <h1>FRAGRANCE LANE</h1>
                        </div>
                        <div class="content">
                            <h2>Share Your Thoughts!</h2>
                            <p>Hi %s,</p>
                            <p>We hope you are enjoying your recent purchase from Fragrance Lane.</p>
                            <p>We'd love to hear your thoughts! Your feedback helps us improve and helps other customers make great choices.</p>
                            <div style="margin-top: 30px;">
                                %s
                            </div>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 Fragrance Lane. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
            """.formatted(frontendUrl, order.getUser().getUsername(), itemsHtml.toString());

            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("Review request email sent to " + order.getUser().getEmail());

        } catch (Exception e) {
            System.err.println("Failed to send review request email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
