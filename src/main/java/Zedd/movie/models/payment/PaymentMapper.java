package Zedd.movie.models.payment;

import Zedd.movie.models.payment.res.PaymentResponse;
import org.springframework.stereotype.Service;

@Service
public class PaymentMapper {

  public PaymentResponse toResponse(Payment payment) {
    return PaymentResponse.builder()
        .id(payment.getId())
        .reservationId(payment.getReservation().getId())
        .amount(payment.getAmount())
        .paymentStatus(payment.getPaymentStatus())
        .createdAt(payment.getCreatedAt())
        .updatedAt(payment.getUpdatedAt())
        .paidAt(payment.getPaidAt())
        .build();
  }
}