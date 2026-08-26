package Zedd.movie.models.reservation;

import Zedd.movie.common.PagingResponse;
import Zedd.movie.common.WebResponse;
import Zedd.movie.enums.ReservationSortField;
import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.reservation.req.CreateReservationRequest;
import Zedd.movie.models.reservation.res.ReservationResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Reservation", description = "Reservation API")
@RequiredArgsConstructor
public class ReservationController {

  private final ReservationService reservationService;

  @PostMapping("/reservations")
  @ResponseStatus(HttpStatus.CREATED)
  public WebResponse<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {

    ReservationResponse response = this.reservationService.createReservation(request);

    return WebResponse.<ReservationResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping("/reservations/{reservationId}")
  public WebResponse<ReservationResponse> getReservation(@PathVariable Long reservationId) {

    ReservationResponse response = this.reservationService.getReservation(reservationId);

    return WebResponse.<ReservationResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping("/reservations")
  public WebResponse<List<ReservationResponse>> getMyReservations(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt")
        .descending());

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

  @GetMapping("/admin/reservations")
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<List<ReservationResponse>> getAllReservations(
      @RequestParam(required = false) Long userId,
      @RequestParam(required = false) ReservationStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "CREATED_AT") ReservationSortField sortBy,
      @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

    Sort sort = Sort.by(direction, sortBy.getFieldName());
    Pageable pageable = PageRequest.of(page, size, sort);

    Page<ReservationResponse> reservations = reservationService.getAllReservations(userId, status, pageable);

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

  @DeleteMapping("/reservations/{reservationId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cancelReservation(
      @PathVariable Long reservationId
  ) {

    reservationService.cancelReservation(reservationId);
  }
}
