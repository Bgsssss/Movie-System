package Zedd.movie.models.seat;

import Zedd.movie.models.seat.req.CreateSeatRequest;
import Zedd.movie.models.seat.req.UpdateSeatRequest;
import Zedd.movie.models.seat.res.SeatResponse;
import Zedd.movie.common.WebResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/theaters/{theaterId}/seats")
@RequiredArgsConstructor
@Tag(name = "Seat", description = "Seat API")
public class SeatController {

  private final SeatService seatService;

  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<SeatResponse> createSeat(
      @PathVariable Long theaterId,
      @Valid @RequestBody CreateSeatRequest request
  ) {

    SeatResponse response =
        seatService.createSeat(theaterId, request);

    return WebResponse.<SeatResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<List<SeatResponse>> getSeats(@PathVariable Long theaterId) {

    List<SeatResponse> response =
        seatService.getSeatsByTheater(theaterId);

    return WebResponse.<List<SeatResponse>>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      path = "/{seatId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<SeatResponse> getSeat(
      @PathVariable Long theaterId,
      @PathVariable Long seatId
  ) {

    SeatResponse response =
        seatService.getSeatById(theaterId, seatId);

    return WebResponse.<SeatResponse>builder()
        .data(response)
        .build();
  }

  @PatchMapping(
      path = "/{seatId}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<SeatResponse> updateSeat(
      @PathVariable Long theaterId,
      @PathVariable Long seatId,
      @Valid @RequestBody UpdateSeatRequest request
  ) {

    SeatResponse response =
        seatService.updateSeat(
            theaterId,
            seatId,
            request
        );

    return WebResponse.<SeatResponse>builder()
        .data(response)
        .build();
  }

  @DeleteMapping(
      path = "/{seatId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<String> deleteSeat(
      @PathVariable Long theaterId,
      @PathVariable Long seatId
  ) {

    seatService.deleteSeat(theaterId, seatId);

    return WebResponse.<String>builder()
        .data("Seat deleted successfully")
        .build();
  }
}