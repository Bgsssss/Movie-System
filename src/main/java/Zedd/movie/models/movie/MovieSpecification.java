package Zedd.movie.models.movie;


import Zedd.movie.enums.MovieGenre;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MovieSpecification {

  private MovieSpecification() {
  }

  public static Specification<Movie> filterBy(String title, MovieGenre genre, String language, Boolean isActive) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (StringUtils.hasText(title)) {
        predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
      }

      if (Objects.nonNull(genre)) {
        predicates.add(cb.isTrue(
            cb.function("array_contains", Boolean.class, root.get("genres"), cb.literal(genre))
        ));
      }

      if (StringUtils.hasText(language)) {
        predicates.add(cb.equal(cb.lower(root.get("language")), language.toLowerCase()));
      }

      if (Objects.nonNull(isActive)) {
        predicates.add(cb.equal(root.get("isActive"), isActive));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }

}
