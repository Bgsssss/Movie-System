package Zedd.movie.models.showtimes;

import Zedd.movie.common.PagingResponse;
import Zedd.movie.common.WebResponse;
import Zedd.movie.enums.DashboardRange;
import Zedd.movie.models.dashboard.DashboardService;
import Zedd.movie.models.dashboard.res.UpcomingShowResponse;
import Zedd.movie.models.showtimes.req.CreateShowtimeRequest;
import Zedd.movie.models.showtimes.req.UpdateShowtimeRequest;
import Zedd.movie.models.showtimes.res.ShowtimeResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/showtimes")
@Tag(name = "Showtime", description = "Showtime API")
public class ShowtimeController {

  private final ShowtimeService showtimeService;
  private final DashboardService dashboardService;

  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize(
      "hasAnyRole('ADMIN', 'SUPER_ADMIN')"
  )
  @ResponseStatus(HttpStatus.CREATED)
  public WebResponse<ShowtimeResponse> createShowtime(@Valid @RequestBody CreateShowtimeRequest request) {

    ShowtimeResponse response = this.showtimeService.createShowtime(request);

    return WebResponse.<ShowtimeResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<List<ShowtimeResponse>> getShowtimes(
      @PageableDefault(
      page = 0,
      size = 10,
      sort = "startTime",
      direction = Sort.Direction.ASC
  )
      Pageable pageable) {

    Page<ShowtimeResponse> page = this.showtimeService.getShowtimes(pageable);

    return WebResponse.<List<ShowtimeResponse>>builder()
        .data(page.getContent())
        .paging(
            PagingResponse.builder()
                .currentPage(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPage(page.getTotalPages())
                .build()
        )
        .build();
  }

  @GetMapping(
      path = "/{showtimeId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<ShowtimeResponse> getShowtimeById(@PathVariable Long showtimeId) {

    ShowtimeResponse response = this.showtimeService.getShowtimeById(showtimeId);

    return WebResponse.<ShowtimeResponse>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      path = "/movie/{movieId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<List<ShowtimeResponse>> getShowtimesByMovie(@PathVariable Long movieId) {

    List<ShowtimeResponse> response = this.showtimeService.getShowtimesByMovie(movieId);

    return WebResponse.<List<ShowtimeResponse>>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      path = "/theater/{theaterId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<List<ShowtimeResponse>> getShowtimesByTheater(@PathVariable Long theaterId) {

    List<ShowtimeResponse> response = showtimeService.getShowtimesByTheater(theaterId);

    return WebResponse.<List<ShowtimeResponse>>builder()
        .data(response)
        .build();
  }

  @GetMapping(
      path = "/movie/{movieId}/date",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public WebResponse<List<ShowtimeResponse>> getShowtimesByMovieAndDate(
      @PathVariable Long movieId,
      @RequestParam LocalDate date) {

    List<ShowtimeResponse> response = showtimeService.getShowtimesByMovieAndDate(movieId, date);

    return WebResponse.<List<ShowtimeResponse>>builder()
        .data(response)
        .build();
  }

  @PatchMapping(
      path = "/{showtimeId}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize(
      "hasAnyRole('ADMIN', 'SUPER_ADMIN')"
  )
  public WebResponse<ShowtimeResponse> updateShowtime(
      @PathVariable Long showtimeId,
      @Valid @RequestBody UpdateShowtimeRequest request) {

    ShowtimeResponse response = this.showtimeService.updateShowtime(showtimeId, request);

    return WebResponse.<ShowtimeResponse>builder()
        .data(response)
        .build();
  }

  @DeleteMapping("/{showtimeId}")
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public WebResponse<String>deleteShowtime(@PathVariable Long showtimeId) {
    showtimeService.deleteShowtime(showtimeId);
    return WebResponse.<String>builder()
        .data("Showtime deleted successfully")
        .build();
  }

  @GetMapping("/upcoming")
  public WebResponse<List<UpcomingShowResponse>> getUpcomingShows(
      @RequestParam DashboardRange range,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

    List<UpcomingShowResponse> response = dashboardService.getUpcomingShows(range, startDate, endDate);

    return WebResponse.<List<UpcomingShowResponse>>builder()
        .data(response)
        .build();
  }

}