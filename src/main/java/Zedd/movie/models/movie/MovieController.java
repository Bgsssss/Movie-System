package Zedd.movie.models.movie;

import Zedd.movie.enums.MovieGenre;
import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
  public ResponseEntity<MovieResponse> createMovie(
      @Valid
      @RequestBody
      CreateMovieRequest request) {

    MovieResponse response = movieService.createMovie(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(response);
  }

  @PatchMapping(
      path = "/{idMovie}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public ResponseEntity<MovieResponse> updateMovie(
      @Valid
      @RequestBody UpdateMovieRequest request,
      @PathVariable("idMovie") Long idMovie) {

    return ResponseEntity.ok(movieService.updateMovie(idMovie, request));
  }

  @DeleteMapping(
      path = "/{idMovie}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public ResponseEntity<MovieResponse> deleteMovie(@PathVariable("idMovie") Long idMovie) {
    movieService.deleteMovie(idMovie);
    return ResponseEntity.noContent()
        .build();
  }

  @GetMapping(
      path = "/admin",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public ResponseEntity<Page<MovieResponse>> searchMoviesAsAdmin(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) MovieGenre genre,
      @RequestParam(required = false) String language,
      @RequestParam(required = false) Boolean isActive,
      @PageableDefault(size = 12, sort = "title") Pageable pageable
  ){
    Page<MovieResponse> responses = movieService.searchMovies(title, genre, language, isActive, pageable);
    return ResponseEntity.ok(responses);
  }

  // Endpoint User

  @GetMapping(
      path = "/{idMovie}",
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  public ResponseEntity<MovieResponse> getMovie(@PathVariable("idMovie") Long idMovie) {
    return ResponseEntity.ok(movieService.getMovieById(idMovie));
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Page<MovieResponse>> searchMovies(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) MovieGenre genre,
      @RequestParam(required = false) String language,
      @ParameterObject
      @PageableDefault(size = 12, sort = "title") Pageable pageable
  ){
    Page<MovieResponse> responses = movieService.searchMovies(title, genre, language, true, pageable);
    return ResponseEntity.ok(responses);
  }

}
