package Zedd.movie.models.movie;

import Zedd.movie.models.movie.req.SearchMovieRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MovieSpecification {

  private MovieSpecification() {
  }

  public static Specification<Movie> filterBy(SearchMovieRequest request) {

    return (root, query, cb) -> {

      List<Predicate> predicates = new ArrayList<>();

      if (StringUtils.hasText(request.getTitle())) {
        predicates.add(
            cb.like(
                cb.lower(root.get("title")),
                "%" + request.getTitle().toLowerCase() + "%"
            )
        );
      }

      if (Objects.nonNull(request.getGenre())) {

        predicates.add(
            cb.greaterThan(
                cb.function(
                    "array_position",
                    Integer.class,
                    root.get("genres"),
                    cb.literal(request.getGenre().name())
                ),
                0
            )
        );
      }

      if (StringUtils.hasText(request.getLanguage())) {
        predicates.add(
            cb.equal(
                cb.lower(root.get("language")),
                request.getLanguage().toLowerCase()
            )
        );
      }

      if (Objects.nonNull(request.getIsActive())) {
        predicates.add(
            cb.equal(
                root.get("isActive"),
                request.getIsActive()
            )
        );
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}