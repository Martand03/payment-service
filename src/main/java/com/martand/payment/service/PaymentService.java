package com.martand.payment.service;

import com.martand.payment.dto.PaymentRequest;
import com.martand.payment.dto.PaymentResponse;
import com.martand.payment.entity.Payment;
import com.martand.payment.mapper.PaymentMapper;
import com.martand.payment.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    @Transactional
    public PaymentResponse createPayment(String key, PaymentRequest paymentRequest){

        //check existing payment
        Optional<Payment> existingPayment = paymentRepository.
                findByOrderIdAndIdempotencyKey(paymentRequest.getOrderId(), key);

        if(existingPayment.isPresent()){
            return deserialize(existingPayment.get().getResponseSnapshot());
        }

        Payment payment = paymentMapper.toEntity(paymentRequest);
        payment.setStatus("INITIATED");
        payment.setIdempotencyKey(key);
        payment.setCreatedAt(LocalDateTime.now());

        try {
            paymentRepository.save(payment);
        }catch (DataIntegrityViolationException ex){
            Payment saved =
                    paymentRepository.findByOrderIdAndIdempotencyKey(paymentRequest.getOrderId(),
                            key).orElseThrow();

            return deserialize(saved.getResponseSnapshot());
        }

        PaymentResponse paymentResponse = new PaymentResponse(payment.getId(), payment.getStatus());
        payment.setResponseSnapshot(serialize(paymentResponse));
        paymentRepository.save(payment);

        return paymentResponse;
    }

    private String serialize(PaymentResponse paymentResponse){
        try{
            return new ObjectMapper().writeValueAsString(paymentResponse);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    private PaymentResponse deserialize(String json){
        try{
            return new ObjectMapper().readValue(json, PaymentResponse.class);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

}
