package Zedd.movie.models.movie;

import Zedd.movie.common.PagingResponse;
import Zedd.movie.common.WebResponse;
import Zedd.movie.enums.MovieGenre;
import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.SearchMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Tag(name = "Movie", description = "Movie API")
public class MovieController {

  private final MovieService movieService;

  // Endpoint Admin

  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<MovieResponse> createMovie(
      @Valid
      @RequestBody
      CreateMovieRequest request) {

    MovieResponse response = this.movieService.createMovie(request);
    return WebResponse.<MovieResponse>builder()
        .data(response)
        .build();
  }

  @PatchMapping(
      path = "/{movieId}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<MovieResponse> updateMovie(
      @Valid
      @RequestBody UpdateMovieRequest request,
      @PathVariable("movieId") Long movieId) {

    MovieResponse response = this.movieService.updateMovie(movieId, request);
    return WebResponse.<MovieResponse>builder()
        .data(response)
        .build();
  }

  @DeleteMapping(
      path = "/{movieId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<String> deleteMovie(@PathVariable("movieId") Long movieId) {
    movieService.deleteMovie(movieId);
    return WebResponse.<String>builder()
        .data("Movie deleted successfully")
        .build();
  }

  @GetMapping(
      path = "/admin",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public WebResponse<List<MovieResponse>> searchMoviesAdmin(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) MovieGenre genre,
      @RequestParam(required = false) String language,
      @RequestParam(required = false) Boolean isActive,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size
  ) {

    SearchMovieRequest request = SearchMovieRequest.builder()
        .title(title)
        .genre(genre)
        .language(language)
        .isActive(isActive)
        .page(page)
        .size(size)
        .build();

    Page<MovieResponse> movies = movieService.searchMoviesAdmin(request);

    return WebResponse.<List<MovieResponse>>builder()
        .data(movies.getContent())
        .paging(
            PagingResponse.builder()
                .currentPage(movies.getNumber())
                .totalPage(movies.getTotalPages())
                .size(movies.getSize())
                .totalElements(movies.getTotalElements())
                .build()
        )
        .build();
  }

  // Endpoint User

  @GetMapping(
      path = "/{movieId}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public ResponseEntity<MovieResponse> getMovie(@PathVariable("movieId") Long movieId) {
    return ResponseEntity.ok(movieService.getMovieById(movieId));
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public WebResponse<List<MovieResponse>> searchMovies(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) MovieGenre genre,
      @RequestParam(required = false) String language,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size
  ) {

    SearchMovieRequest request = SearchMovieRequest.builder()
        .title(title)
        .genre(genre)
        .language(language)
        .page(page)
        .size(size)
        .build();

    Page<MovieResponse> movies = movieService.searchMovies(request);

    return WebResponse.<List<MovieResponse>>builder()
        .data(movies.getContent())
        .paging(
            PagingResponse.builder()
                .currentPage(movies.getNumber())
                .totalPage(movies.getTotalPages())
                .size(movies.getSize())
                .totalElements(movies.getTotalElements())
                .build()
        )
        .build();
  }

}
