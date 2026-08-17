package Zedd.movie.models.reservation;

import Zedd.movie.common.PagingResponse;
import Zedd.movie.common.WebResponse;
import Zedd.movie.models.reservation.req.CreateReservationRequest;
import Zedd.movie.models.reservation.res.ReservationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SUPER_ADMIN')")
public class ReservationController {

  private final ReservationService reservationService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public WebResponse<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {

    ReservationResponse response = this.reservationService.createReservation(request);

    return WebResponse.<ReservationResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping("/{reservationId}")
  public WebResponse<ReservationResponse> getReservation(@PathVariable Long reservationId) {

    ReservationResponse response = this.reservationService.getReservation(reservationId);

    return WebResponse.<ReservationResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping
  public WebResponse<List<ReservationResponse>> getMyReservations(Pageable pageable) {

    Page<ReservationResponse> reservations = this.reservationService.getMyReservations(pageable);

    return WebResponse.<List<ReservationResponse>>builder()
        .data(reservations.getContent())
        .paging(
            PagingResponse.builder()
            .currentPage(reservations.getNumber())
            .totalPage(reservations.getTotalPages())
            .size(reservations.getSize())
            .totalElements(reservations.getTotalElements())
            .build()
        )
        .build();
  }

  @DeleteMapping("/{reservationId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cancelReservation(
      @PathVariable Long reservationId
  ) {

    reservationService.cancelReservation(reservationId);
  }
}
