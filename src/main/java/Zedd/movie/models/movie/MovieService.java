package Zedd.movie.models.movie;

import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.SearchMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import org.springframework.data.domain.Page;

public interface MovieService {
  MovieResponse createMovie(CreateMovieRequest request);

  MovieResponse updateMovie(Long movieId, UpdateMovieRequest request);

  void deleteMovie(Long movieId);

  MovieResponse getMovieById(Long movieId);

  Page<MovieResponse> searchMovies(SearchMovieRequest request);

  Page<MovieResponse> searchMoviesAdmin(SearchMovieRequest request);

}
