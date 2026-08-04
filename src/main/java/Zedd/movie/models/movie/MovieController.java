package Zedd.movie.models.movie;

import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public ResponseEntity<MovieResponse> createMovie(
      @Valid
      @RequestBody
      CreateMovieRequest request){

    MovieResponse response = movieService.createMovie(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PutMapping(
      path = "/{idMovie}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE
  )
  @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
  public ResponseEntity<MovieResponse> updateMovie(){

  }

}
