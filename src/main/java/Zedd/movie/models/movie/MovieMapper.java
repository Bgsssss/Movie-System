package Zedd.movie.models.movie;

import Zedd.movie.enums.MovieGenre;
import Zedd.movie.models.movie.req.CreateMovieRequest;
import Zedd.movie.models.movie.req.UpdateMovieRequest;
import Zedd.movie.models.movie.res.MovieResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MovieMapper {

  public Movie toMovie(final CreateMovieRequest request) {
    return Movie.builder()
        .title(request.getTitle())
        .description(request.getDescription())
        .durationMinutes(request.getDurationMinutes())
        .genres(request.getGenres()
            .stream()
            .map(Enum::name)
            .toArray(String[]::new)
        )
        .language(request.getLanguage())
        .posterUrl(request.getPosterUrl())
        .rating(request.getRating())
        .isActive(request.getIsActive())
        .build();
  }

  public void updateMovie(Movie movie, UpdateMovieRequest request) {
    if (Objects.nonNull(request.getTitle())) {
      movie.setTitle(request.getTitle());
    }
    if (Objects.nonNull(request.getDescription())) {
      movie.setDescription(request.getDescription());
    }
    if (Objects.nonNull(request.getDurationMinutes())) {
      movie.setDurationMinutes(request.getDurationMinutes());
    }
    if (Objects.nonNull(request.getGenres())) {
      movie.setGenres(request.getGenres()
          .stream()
          .map(Enum::name)
          .toArray(String[]::new)
      );
    }
    if (Objects.nonNull(request.getLanguage())) {
      movie.setLanguage(request.getLanguage());
    }
    if (Objects.nonNull(request.getPosterUrl())) {
      movie.setPosterUrl(request.getPosterUrl());
    }
    if (Objects.nonNull(request.getRating())) {
      movie.setRating(request.getRating());
    }
    if (Objects.nonNull(request.getIsActive())) {
      movie.setIsActive(request.getIsActive());
    }

  }

  public MovieResponse toMovieResponse(Movie movie) {
    return MovieResponse.builder()
        .id(movie.getId())
        .title(movie.getTitle())
        .description(movie.getDescription())
        .durationMinutes(movie.getDurationMinutes())
        .genres(Arrays.stream(movie.getGenres())
            .map(MovieGenre::valueOf)
            .toList()
        )
        .isActive(movie.getIsActive())
        .language(movie.getLanguage())
        .posterUrl(movie.getPosterUrl())
        .rating(movie.getRating())
        .createdDate(movie.getCreatedDate())
        .lastModifiedDate(movie.getLastModifiedDate())
        .build();
  }

}
