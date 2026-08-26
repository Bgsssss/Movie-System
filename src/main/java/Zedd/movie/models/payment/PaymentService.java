package Zedd.movie.models.payment;

import Zedd.movie.models.payment.req.CreatePaymentRequest;
import Zedd.movie.models.payment.res.PaymentResponse;

public interface PaymentService {

  PaymentResponse createPayment(CreatePaymentRequest request);

  PaymentResponse pay(Long paymentId);
}