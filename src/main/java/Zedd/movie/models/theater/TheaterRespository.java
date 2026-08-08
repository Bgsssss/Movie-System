package Zedd.movie.models.theater;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TheaterRespository extends JpaRepository<Theater, Long>, JpaSpecificationExecutor<Theater> {
}
