package Zedd.movie.models.seat;

import Zedd.movie.models.seat.req.CreateSeatRequest;
import Zedd.movie.models.seat.req.UpdateSeatRequest;
import Zedd.movie.models.seat.res.SeatResponse;

import java.util.List;

public interface SeatService {

  SeatResponse createSeat(
      Long theaterId,
      CreateSeatRequest request
  );

  List<SeatResponse> getSeatsByTheater(
      Long theaterId
  );

  SeatResponse getSeatById(
      Long theaterId,
      Long seatId
  );

  SeatResponse updateSeat(
      Long theaterId,
      Long seatId,
      UpdateSeatRequest request
  );

  void deleteSeat(
      Long theaterId,
      Long seatId
  );
}