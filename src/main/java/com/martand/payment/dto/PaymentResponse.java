package com.martand.payment.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class PaymentResponse {
    private UUID paymentId;
    private String status;
}
