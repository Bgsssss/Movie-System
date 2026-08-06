package Zedd.movie.models.movie.impl;

import Zedd.movie.enums.MovieGenre;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.movie.*;
import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.SearchMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieServiceImpl implements MovieService {

  private final MovieRepository movieRepository;
  private final MovieMapper movieMapper;

  @Override
  @Transactional
  public MovieResponse createMovie(CreateMovieRequest request) {
    final Movie movie = movieMapper.toMovie(request);
    final Movie saved = this.movieRepository.save(movie);
    return movieMapper.toMovieResponse(saved);
  }

  @Override
  @Transactional
  public MovieResponse updateMovie(Long MovieId, UpdateMovieRequest request) {
    final Movie movie = this.movieRepository.findById(MovieId)
        .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND, MovieId));

    movieMapper.updateMovie(movie, request);
    final Movie saved = this.movieRepository.save(movie);
    return movieMapper.toMovieResponse(saved);
  }

  @Override
  public void deleteMovie(Long MovieId) {
    final Movie movie = this.movieRepository.findById(MovieId)
        .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND, MovieId));
    // soft delete
    movie.setIsActive(false);
    this.movieRepository.save(movie);
  }

  @Override
  @Transactional(readOnly = true)
  public MovieResponse getMovieById(Long MovieId) {
    Movie movie = movieRepository.findById(MovieId)
        .orElseThrow(() -> new BusinessException(ErrorCode.MOVIE_NOT_FOUND, MovieId));
    return movieMapper.toMovieResponse(movie);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovieResponse> searchMovies(SearchMovieRequest request) {

    request.setIsActive(true);

    Pageable pageable = PageRequest.of(
        request.getPage(),
        request.getSize(),
        Sort.by("title").ascending()
    );

    return movieRepository.findAll(
        MovieSpecification.filterBy(request),
        pageable
    ).map(movieMapper::toMovieResponse);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MovieResponse> searchMoviesAdmin(SearchMovieRequest request) {
    Pageable pageable = PageRequest.of(
        request.getPage(),
        request.getSize(),
        Sort.by("title").ascending()
    );

    return movieRepository.findAll(
        MovieSpecification.filterBy(request),
        pageable
    ).map(movieMapper::toMovieResponse);
  }
}
