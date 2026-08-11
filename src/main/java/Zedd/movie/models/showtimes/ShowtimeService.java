package Zedd.movie.models.showtimes;

import Zedd.movie.models.showtimes.req.CreateShowtimeRequest;
import Zedd.movie.models.showtimes.req.UpdateShowtimeRequest;
import Zedd.movie.models.showtimes.res.ShowtimeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface ShowtimeService {
  ShowtimeResponse createShowtime(CreateShowtimeRequest request);

  Page<ShowtimeResponse> getShowtimes(Pageable pageable);

  ShowtimeResponse getShowtimeById(Long showtimeId);

  List<ShowtimeResponse> getShowtimesByMovie(Long movieId);

  List<ShowtimeResponse> getShowtimesByTheater(Long theaterId);

  List<ShowtimeResponse> getShowtimesByMovieAndDate(Long movieId, LocalDate date);

  ShowtimeResponse updateShowtime(Long showtimeId, UpdateShowtimeRequest request);

  void deleteShowtime(Long showtimeId);
}
