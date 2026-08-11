package Zedd.movie.models.showtimes.impl;

import Zedd.movie.enums.ShowtimeStatus;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.movie.Movie;
import Zedd.movie.models.movie.MovieRepository;
import Zedd.movie.models.showtimes.Showtime;
import Zedd.movie.models.showtimes.ShowtimeMapper;
import Zedd.movie.models.showtimes.ShowtimeRepository;
import Zedd.movie.models.showtimes.ShowtimeService;
import Zedd.movie.models.showtimes.req.CreateShowtimeRequest;
import Zedd.movie.models.showtimes.req.UpdateShowtimeRequest;
import Zedd.movie.models.showtimes.res.ShowtimeResponse;
import Zedd.movie.models.theater.Theater;
import Zedd.movie.models.theater.TheaterRespository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ShowtimeServiceImpl implements ShowtimeService {

  private final ShowtimeRepository showtimeRepository;
  private final MovieRepository movieRepository;
  private final TheaterRespository theaterRespository;
  private final ShowtimeMapper showtimeMapper;

  @Override
  @Transactional
  public ShowtimeResponse createShowtime(CreateShowtimeRequest request) {

    validateTime(request.getStartTime(), request.getEndTime());

    Movie movie = this.movieRepository.findById(request.getMovieId())
        .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND, request.getMovieId()));

    Theater theater = this.theaterRespository.findById(request.getTheaterId())
        .orElseThrow(() -> new BusinessException(ErrorCode.THEATER_NOT_FOUND, request.getTheaterId()));

    validateScheduleConflict(theater.getId(), request.getStartTime(),
        request.getEndTime(), null);

    Showtime showtime = this.showtimeMapper.toShowtime(request);

    showtime.setMovie(movie);
    showtime.setTheater(theater);

    Showtime saved = this.showtimeRepository.save(showtime);

    return this.showtimeMapper.toShowtimeResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ShowtimeResponse> getShowtimes(Pageable pageable) {

    return this.showtimeRepository.findAll(pageable)
        .map(showtimeMapper::toShowtimeResponse);
  }

  @Override
  @Transactional(readOnly = true)
  public ShowtimeResponse getShowtimeById(Long showtimeId) {

    Showtime showtime = findShowtimeById(showtimeId);

    return this.showtimeMapper.toShowtimeResponse(showtime);
  }

  @Override
  @Transactional(readOnly = true)
  public List<ShowtimeResponse> getShowtimesByMovie(Long movieId) {

    if (!this.movieRepository.existsById(movieId)) {
      throw new BusinessException(ErrorCode.MOVIE_NOT_FOUND, movieId);
    }

    return this.showtimeRepository
        .findAllByMovieId(movieId)
        .stream()
        .map(showtimeMapper::toShowtimeResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ShowtimeResponse> getShowtimesByTheater(Long theaterId) {

    if (!this.theaterRespository.existsById(theaterId)) {
      throw new BusinessException(
          ErrorCode.THEATER_NOT_FOUND,
          theaterId
      );
    }

    return this.showtimeRepository
        .findAllByTheaterId(theaterId)
        .stream()
        .map(showtimeMapper::toShowtimeResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ShowtimeResponse> getShowtimesByMovieAndDate(Long movieId, LocalDate date) {

    if (!this.movieRepository.existsById(movieId)) {
      throw new BusinessException(
          ErrorCode.MOVIE_NOT_FOUND,
          movieId
      );
    }

    LocalDateTime start = date.atStartOfDay();

    LocalDateTime end = date.plusDays(1).atStartOfDay();

    return this.showtimeRepository
        .findAllByMovieIdAndStartTimeBetween(
            movieId,
            start,
            end
        )
        .stream()
        .map(showtimeMapper::toShowtimeResponse)
        .toList();
  }

  @Override
  @Transactional
  public ShowtimeResponse updateShowtime(Long showtimeId, UpdateShowtimeRequest request) {

    Showtime showtime = findShowtimeById(showtimeId);

    Long theaterId = showtime.getTheater().getId();

    if (Objects.nonNull(request.getTheaterId())) {
      Theater theater = this.theaterRespository.findById(request.getTheaterId())
              .orElseThrow(() -> new BusinessException(ErrorCode.THEATER_NOT_FOUND, request.getTheaterId()));

      theaterId = theater.getId();
      showtime.setTheater(theater);
    }

    if (Objects.nonNull(request.getMovieId())) {

      Movie movie = movieRepository.findById(request.getMovieId())
              .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND, request.getMovieId()));

      showtime.setMovie(movie);
    }

    LocalDateTime startTime =
        request.getStartTime() != null
            ? request.getStartTime()
            : showtime.getStartTime();

    LocalDateTime endTime =
        request.getEndTime() != null
            ? request.getEndTime()
            : showtime.getEndTime();

    validateTime(startTime, endTime);

    validateScheduleConflict(
        theaterId,
        startTime,
        endTime,
        showtimeId
    );

    showtimeMapper.updateShowtime(showtime, request);

    Showtime updated = showtimeRepository.save(showtime);

    return showtimeMapper.toShowtimeResponse(updated);
  }

  @Override
  @Transactional
  public void deleteShowtime(Long showtimeId) {

    Showtime showtime = findShowtimeById(showtimeId);

    showtime.setStatus(ShowtimeStatus.CANCELLED);

    showtimeRepository.save(showtime);
  }

  private Showtime findShowtimeById(Long showtimeId) {

    return showtimeRepository.findById(showtimeId)
        .orElseThrow(() -> new BusinessException(ErrorCode.SHOWTIME_NOT_FOUND, showtimeId));
  }

  private void validateTime(LocalDateTime startTime, LocalDateTime endTime) {

    if (!endTime.isAfter(startTime)) {
      throw new BusinessException(ErrorCode.INVALID_SHOWTIME_TIME);
    }
  }

  private void validateScheduleConflict(Long theaterId, LocalDateTime startTime,
                                        LocalDateTime endTime, Long showtimeId) {

    boolean conflict = this.showtimeRepository.existsScheduleConflict(
        theaterId,
        startTime,
        endTime,
        showtimeId,
        ShowtimeStatus.CANCELLED
    );

    if (conflict) {
      throw new BusinessException(ErrorCode.SHOWTIME_CONFLICT);
    }
  }
}