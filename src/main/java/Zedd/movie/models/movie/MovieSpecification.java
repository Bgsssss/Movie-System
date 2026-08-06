package Zedd.movie.models.movie;

import Zedd.movie.enums.MovieGenre;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MovieSpecification {

  private MovieSpecification() {
  }

  public static Specification<Movie> filterBy(
      String title,
      MovieGenre genre,
      String language,
      Boolean isActive
  ) {

    return (root, query, cb) -> {

      List<Predicate> predicates = new ArrayList<>();

      // Filter berdasarkan title
      if (StringUtils.hasText(title)) {
        predicates.add(
            cb.like(
                cb.lower(root.get("title")),
                "%" + title.toLowerCase() + "%"
            )
        );
      }

      if (Objects.nonNull(genre)) {
        predicates.add(
            cb.isNotNull(
                cb.function(
                    "array_position",
                    Integer.class,
                    root.get("genres"),
                    cb.literal(genre.name())
                )
            )
        );
      }

      // Filter berdasarkan language
      if (StringUtils.hasText(language)) {
        predicates.add(
            cb.equal(
                cb.lower(root.get("language")),
                language.toLowerCase()
            )
        );
      }

      // Filter berdasarkan status aktif
      if (Objects.nonNull(isActive)) {
        predicates.add(
            cb.equal(
                root.get("isActive"),
                isActive
            )
        );
      }

      return cb.and(
          predicates.toArray(new Predicate[0])
      );
    };
  }
}