package com.shopit.service;

import com.shopit.model.Order;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendMail(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("\"Shop-It\" <" + fromEmail + ">");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Email send failed: " + e.getMessage());
        }
    }

    public String invoiceTemplate(Order order) {
        StringBuilder itemsHtml = new StringBuilder();
        for (Map<String, Object> item : order.getItems()) {
            Map<String, Object> product = (Map<String, Object>) item.get("product");
            String title = product != null ? String.valueOf(product.get("title")) : "Unknown";
            Object qty = item.get("quantity");
            double price = 0;
            if (product != null) {
                double p = product.get("price") != null ? Double.parseDouble(String.valueOf(product.get("price"))) : 0;
                double disc = product.get("discountPercentage") != null ? Double.parseDouble(String.valueOf(product.get("discountPercentage"))) : 0;
                price = Math.round(p * (1 - disc / 100));
            }
            itemsHtml.append("<tr>")
                    .append("<td align=\"left\" width=\"60%\" style=\"padding: 6px 12px;font-family: 'Source Sans Pro', Helvetica, Arial, sans-serif; font-size: 16px; line-height: 24px;\">").append(title).append("</td>")
                    .append("<td align=\"left\" width=\"20%\" style=\"padding: 6px 12px;font-family: 'Source Sans Pro', Helvetica, Arial, sans-serif; font-size: 16px; line-height: 24px;\">").append(qty).append("</td>")
                    .append("<td align=\"left\" width=\"20%\" style=\"padding: 6px 12px;font-family: 'Source Sans Pro', Helvetica, Arial, sans-serif; font-size: 16px; line-height: 24px;\">$").append(price).append("</td>")
                    .append("</tr>");
        }

        Map<String, Object> addr = order.getSelectedAddress();
        String name    = addr != null ? String.valueOf(addr.getOrDefault("name", "")) : "";
        String street  = addr != null ? String.valueOf(addr.getOrDefault("street", "")) : "";
        String city    = addr != null ? String.valueOf(addr.getOrDefault("city", "")) : "";
        String state   = addr != null ? String.valueOf(addr.getOrDefault("state", "")) : "";
        String pin     = addr != null ? String.valueOf(addr.getOrDefault("pinCode", "")) : "";
        String phone   = addr != null ? String.valueOf(addr.getOrDefault("phone", "")) : "";

        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>Email Receipt</title></head>" +
                "<body style=\"background-color: #D2C7BA;\">" +
                "<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\">" +
                "<tr><td align=\"center\" bgcolor=\"#D2C7BA\">" +
                "<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" style=\"max-width:600px;\">" +
                "<tr><td align=\"left\" bgcolor=\"#ffffff\" style=\"padding:36px 24px 0;font-family:'Source Sans Pro',Helvetica,Arial,sans-serif;border-top:3px solid #d4dadf;\">" +
                "<h1 style=\"margin:0;font-size:32px;font-weight:700;\">Thank you for your order!</h1></td></tr>" +
                "<tr><td align=\"left\" bgcolor=\"#ffffff\" style=\"padding:24px;font-size:16px;\">" +
                "<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\">" +
                "<tr>" +
                "<td align=\"left\" bgcolor=\"#D2C7BA\" width=\"60%\" style=\"padding:12px;\"><strong>Order #</strong></td>" +
                "<td align=\"left\" bgcolor=\"#D2C7BA\" width=\"20%\" style=\"padding:12px;\"></td>" +
                "<td align=\"left\" bgcolor=\"#D2C7BA\" width=\"20%\" style=\"padding:12px;\"><strong>" + order.getId() + "</strong></td>" +
                "</tr>" +
                itemsHtml +
                "<tr>" +
                "<td align=\"left\" width=\"60%\" style=\"padding:12px;border-top:2px dashed #D2C7BA;border-bottom:2px dashed #D2C7BA;\"><strong>Total</strong></td>" +
                "<td align=\"left\" width=\"20%\" style=\"padding:12px;border-top:2px dashed #D2C7BA;border-bottom:2px dashed #D2C7BA;\"><strong>" + order.getTotalItems() + "</strong></td>" +
                "<td align=\"left\" width=\"20%\" style=\"padding:12px;border-top:2px dashed #D2C7BA;border-bottom:2px dashed #D2C7BA;\"><strong>$" + order.getTotalAmount() + "</strong></td>" +
                "</tr></table></td></tr></table></td></tr>" +
                "<tr><td align=\"center\" bgcolor=\"#D2C7BA\"><table align=\"center\" bgcolor=\"#ffffff\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" style=\"max-width:600px;\">" +
                "<tr><td style=\"padding:24px;font-size:16px;\"><p><strong>Delivery Address</strong></p>" +
                "<p>" + name + "<br>" + street + "<br>" + city + ", " + state + ", " + pin + "</p>" +
                "<p>" + phone + "</p></td></tr></table></td></tr>" +
                "</table></body></html>";
    }
}
