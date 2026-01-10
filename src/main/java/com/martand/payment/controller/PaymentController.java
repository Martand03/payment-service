package com.martand.payment.controller;

import com.martand.payment.dto.PaymentRequest;
import com.martand.payment.dto.PaymentResponse;
import com.martand.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestHeader("Idempotency-Key") String key, @RequestBody PaymentRequest request){

        log.info("Entered paymentController with idempotencyKey:{}", key);
        PaymentResponse response = paymentService.createPayment(key, request);

        return ResponseEntity.ok(response);
    }
 }
