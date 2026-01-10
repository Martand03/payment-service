package com.martand.payment.mapper;

import com.martand.payment.dto.PaymentRequest;
import com.martand.payment.entity.Payment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    Payment toEntity(PaymentRequest payment);
}
