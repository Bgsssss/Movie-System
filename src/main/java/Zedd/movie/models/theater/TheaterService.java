package Zedd.movie.models.theater;

import Zedd.movie.models.theater.req.CreateTheaterRequest;
import Zedd.movie.models.theater.req.SearchTheaterRequest;
import Zedd.movie.models.theater.req.UpdateTheaterRequest;
import Zedd.movie.models.theater.res.TheaterResponse;
import org.springframework.data.domain.Page;

public interface TheaterService {

  TheaterResponse createTheater(CreateTheaterRequest request);

  TheaterResponse updateTheater(Long theaterId, UpdateTheaterRequest request);

  void deleteTheater(Long theaterId);

  TheaterResponse getTheaterById(Long theaterId);

  Page<TheaterResponse> searchTheaters(SearchTheaterRequest request);
}
