package Zedd.movie.models.seat;

import Zedd.movie.models.seat.req.CreateSeatRequest;
import Zedd.movie.models.seat.req.UpdateSeatRequest;
import Zedd.movie.models.seat.res.SeatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeatMapper {

  public Seat toSeat(CreateSeatRequest request) {
    return new Seat();
  }

  public void updateSeat(Seat seat, UpdateSeatRequest request) {

    if (request.getRowLabel() != null) {
      seat.setRowLabel(request.getRowLabel());
    }

    if (request.getColumnNumber() != null) {
      seat.setColumnNumber(request.getColumnNumber());
    }

    if (request.getSeatType() != null) {
      seat.setSeatType(request.getSeatType());
    }

    if (request.getPriceModifier() != null) {
      seat.setPriceModifier(request.getPriceModifier());
    }
  }

  public SeatResponse toSeatResponse(Seat seat) {

    return SeatResponse.builder()
        .id(seat.getId())
        .theaterId(seat.getTheater().getId())
        .rowLabel(seat.getRowLabel())
        .columnNumber(seat.getColumnNumber())
        .seatType(seat.getSeatType())
        .priceModifier(seat.getPriceModifier())
        .build();
  }
}