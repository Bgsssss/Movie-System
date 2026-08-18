package Zedd.movie.models.payment.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentRequest {

  @NotNull
  private Long reservationId;
}