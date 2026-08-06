package Zedd.movie.models.movie;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {

  @Query(value = """
    SELECT *
    FROM movies
    WHERE (:title IS NULL OR LOWER(title) LIKE LOWER(CONCAT('%', :title, '%')))
      AND (:language IS NULL OR LOWER(language) = LOWER(:language))
      AND (:isActive IS NULL OR is_active = :isActive)
      AND (:genre IS NULL OR :genre = ANY(genres))
    """,
      countQuery = """
    SELECT COUNT(*)
    FROM movies
    WHERE (:title IS NULL OR LOWER(title) LIKE LOWER(CONCAT('%', :title, '%')))
      AND (:language IS NULL OR LOWER(language) = LOWER(:language))
      AND (:isActive IS NULL OR is_active = :isActive)
      AND (:genre IS NULL OR :genre = ANY(genres))
    """,
      nativeQuery = true)
  Page<Movie> searchMovies(
      @Param("title") String title,
      @Param("genre") String genre,
      @Param("language") String language,
      @Param("isActive") Boolean isActive,
      Pageable pageable
  );
}
