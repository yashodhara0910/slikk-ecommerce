package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final boolean enabled;
    private final String adminPhone;
    private final String provider;
    private final String twilioAccountSid;
    private final String twilioAuthToken;
    private final String twilioFromNumber;
    private final String fast2smsApiKey;
    private final HttpClient httpClient;

    public NotificationService(
            @Value("${app.notifications.enabled:true}") boolean enabled,
            @Value("${app.notifications.admin-phone:+917899198471}") String adminPhone,
            @Value("${app.notifications.provider:LOG}") String provider,
            @Value("${app.notifications.twilio.account-sid:}") String twilioAccountSid,
            @Value("${app.notifications.twilio.auth-token:}") String twilioAuthToken,
            @Value("${app.notifications.twilio.from-number:}") String twilioFromNumber,
            @Value("${app.notifications.fast2sms.api-key:}") String fast2smsApiKey
    ) {
        this.enabled = enabled;
        this.adminPhone = adminPhone;
        this.provider = provider;
        this.twilioAccountSid = twilioAccountSid;
        this.twilioAuthToken = twilioAuthToken;
        this.twilioFromNumber = twilioFromNumber;
        this.fast2smsApiKey = fast2smsApiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public void notifyAdminNewOrder(Order order) {
        if (!enabled || adminPhone == null || adminPhone.isBlank()) {
            return;
        }

        int totalQty = order.getItems().stream().mapToInt(i -> i.getQuantity()).sum();
        String message = String.format(
                "SLIKK New Order %s | Customer: %s | Items: %d | Total: Rs.%s | Payment: %s",
                order.getOrderNumber(),
                order.getUser().getFullName(),
                totalQty,
                order.getTotalAmount().toPlainString(),
                order.getPayment() != null ? order.getPayment().getPaymentMethod().name() : "N/A"
        );

        try {
            if ("TWILIO".equalsIgnoreCase(provider)
                    && !twilioAccountSid.isBlank()
                    && !twilioAuthToken.isBlank()
                    && !twilioFromNumber.isBlank()) {
                sendViaTwilio(adminPhone, message);
            } else if ("FAST2SMS".equalsIgnoreCase(provider) && !fast2smsApiKey.isBlank()) {
                sendViaFast2Sms(adminPhone, message);
            } else {
                log.info("[SMS ALERT -> {}] {}", adminPhone, message);
            }
        } catch (Exception ex) {
            log.warn("Failed to send order SMS notification to {}: {}", adminPhone, ex.getMessage());
        }
    }

    private void sendViaTwilio(String to, String body) throws Exception {
        String form = "To=" + enc(to) + "&From=" + enc(twilioFromNumber) + "&Body=" + enc(body);
        String auth = Base64.getEncoder()
                .encodeToString((twilioAccountSid + ":" + twilioAuthToken).getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.twilio.com/2010-04-01/Accounts/" + twilioAccountSid + "/Messages.json"))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IllegalStateException("Twilio HTTP " + response.statusCode() + ": " + response.body());
        }
        log.info("Twilio SMS sent to {} for order alert", to);
    }

    private void sendViaFast2Sms(String to, String body) throws Exception {
        String digits = to.replaceAll("[^0-9]", "");
        if (digits.length() > 10 && digits.startsWith("91")) {
            digits = digits.substring(digits.length() - 10);
        }
        String form = "route=q&message=" + enc(body) + "&numbers=" + enc(digits);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.fast2sms.com/dev/bulkV2"))
                .header("authorization", fast2smsApiKey)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IllegalStateException("Fast2SMS HTTP " + response.statusCode() + ": " + response.body());
        }
        log.info("Fast2SMS alert sent to {}", digits);
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

