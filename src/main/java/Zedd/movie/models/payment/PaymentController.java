package Zedd.movie.models.payment;

import Zedd.movie.common.WebResponse;
import Zedd.movie.models.payment.req.CreatePaymentRequest;
import Zedd.movie.models.payment.res.PaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public WebResponse<PaymentResponse> createPayment(
      @Valid @RequestBody CreatePaymentRequest request) {
    PaymentResponse response = paymentService.createPayment(request);
    return WebResponse.<PaymentResponse>builder()
        .data(response)
        .build();
  }

  @PostMapping("/{paymentId}/pay")
  public WebResponse<PaymentResponse> pay(@PathVariable Long paymentId) {
    PaymentResponse response = paymentService.pay(paymentId);
    return WebResponse.<PaymentResponse>builder()
        .data(response)
        .build();
  }
}