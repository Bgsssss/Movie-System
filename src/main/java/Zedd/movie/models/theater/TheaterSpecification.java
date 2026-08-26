package Zedd.movie.models.theater;

import Zedd.movie.models.theater.req.SearchTheaterRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TheaterSpecification {

  private TheaterSpecification() {
  }

  public static Specification<Theater> filterBy(SearchTheaterRequest request) {
    return (root, query, cb) -> {

      List<Predicate> predicates = new ArrayList<>();

      if (StringUtils.hasText(request.getName())) {
        predicates.add(
            cb.like(
                cb.lower(root.get("name")),
                "%" + request.getName().toLowerCase() + "%"
            )
        );
      }

      if (StringUtils.hasText(request.getLocation())) {
        predicates.add(
            cb.like(
                cb.lower(root.get("location")),
                "%" + request.getLocation().toLowerCase() + "%"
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

      return cb.and(
          predicates.toArray(new Predicate[0])
      );
    };
  }
}