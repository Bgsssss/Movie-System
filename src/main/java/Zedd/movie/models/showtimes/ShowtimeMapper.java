package Zedd.movie.models.showtimes;

import Zedd.movie.enums.ShowtimeStatus;
import Zedd.movie.models.showtimes.req.CreateShowtimeRequest;
import Zedd.movie.models.showtimes.req.UpdateShowtimeRequest;
import Zedd.movie.models.showtimes.res.ShowtimeResponse;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class ShowtimeMapper {

  public Showtime toShowtime(CreateShowtimeRequest request) {
    return Showtime.builder()
        .startTime(request.getStartTime())
        .endTime(request.getEndTime())
        .basePrice(request.getBasePrice())
        .status(ShowtimeStatus.SCHEDULED)
        .build();
  }

  public void updateShowtime(Showtime showtime, UpdateShowtimeRequest request) {

    if (Objects.nonNull(request.getStartTime())) {
      showtime.setStartTime(request.getStartTime());
    }

    if (Objects.nonNull(request.getEndTime())) {
      showtime.setEndTime(request.getEndTime());
    }

    if (Objects.nonNull(request.getBasePrice())) {
      showtime.setBasePrice(request.getBasePrice());
    }

    if (Objects.nonNull(request.getStatus())) {
      showtime.setStatus(request.getStatus());
    }
  }

  public ShowtimeResponse toShowtimeResponse(Showtime showtime) {
    return ShowtimeResponse.builder()
        .id(showtime.getId())
        .movieId(showtime.getMovie().getId())
        .theaterId(showtime.getTheater().getId())
        .startTime(showtime.getStartTime())
        .endTime(showtime.getEndTime())
        .basePrice(showtime.getBasePrice())
        .status(showtime.getStatus())
        .createdDate(showtime.getCreatedDate())
        .lastModifiedDate(showtime.getLastModifiedDate())
        .build();
  }
}