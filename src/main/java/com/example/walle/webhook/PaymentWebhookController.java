package com.example.walle.webhook;

import com.example.walle.dto.PaymentWebhookRequest;
import com.example.walle.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {
    private final OrderService orderService;

    @PostMapping("/payment")
    public Map<String, String> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        String orderStatus = "SUCCESS".equals(request.getStatus()) ? "PAID" : "FAILED";
        
        orderService.updateOrderStatus(request.getOrderId(), orderStatus);
        
        return Map.of("message", "Webhook processed");
    }
}
