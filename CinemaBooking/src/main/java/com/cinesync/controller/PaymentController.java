package com.cinesync.controller;

import com.cinesync.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/config")
    public ResponseEntity<?> getConfig() {
        return ResponseEntity.ok(Map.of("key_id", paymentService.getKeyId()));
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> payload) {
        try {
            double amount = ((Number) payload.get("amount")).doubleValue();
            String currency = (String) payload.get("currency");
            String receipt = "receipt_" + System.currentTimeMillis();

            String orderId = paymentService.createOrder(amount, currency, receipt);
            return ResponseEntity.ok(Map.of("order_id", orderId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> payload) {
        String orderId = payload.get("razorpay_order_id");
        String paymentId = payload.get("razorpay_payment_id");
        String signature = payload.get("razorpay_signature");

        if (paymentService.verifySignature(orderId, paymentId, signature)) {
            return ResponseEntity.ok(Map.of("status", "verified"));
        } else {
            return ResponseEntity.status(400).body(Map.of("status", "failed"));
        }
    }
}
