package com.example.walle.service;

import com.example.walle.dto.PaymentRequest;
import com.example.walle.model.Order;
import com.example.walle.model.Payment;
import com.example.walle.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${server.port:8080}")
    private String serverPort;

    public Payment createPayment(PaymentRequest request) {
        Order order = orderService.getOrder(request.getOrderId());
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED state");
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_" + UUID.randomUUID().toString().substring(0, 8));
        payment.setCreatedAt(Instant.now());

        Payment savedPayment = paymentRepository.save(payment);
        
        triggerMockWebhook(savedPayment);
        
        return savedPayment;
    }

    @Async
    void triggerMockWebhook(Payment payment) {
        try {
            Thread.sleep(3000);
            
            String webhookUrl = "http://localhost:" + serverPort + "/api/webhooks/payment";
            
            Map<String, String> webhookData = Map.of(
                "orderId", payment.getOrderId(),
                "paymentId", payment.getPaymentId(),
                "status", "SUCCESS"
            );
            
            restTemplate.postForEntity(webhookUrl, webhookData, String.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updatePaymentStatus(String paymentId, String status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setStatus(status);
        paymentRepository.save(payment);
    }
}
