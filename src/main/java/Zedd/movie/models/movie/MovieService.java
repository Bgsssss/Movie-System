package Zedd.movie.models.movie;

import Zedd.movie.enums.MovieGenre;
import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface MovieService {
  MovieResponse createMovie(CreateMovieRequest request);

  MovieResponse updateMovie(Long id, UpdateMovieRequest request);

  void deleteMovie(Long id);

  MovieResponse getMovieById(Long id);

  Page<MovieResponse> searchMovies(String title,
                                   MovieGenre genre,
                                   String language,
                                   Boolean isActive,
                                   Pageable pageable
  );

}
