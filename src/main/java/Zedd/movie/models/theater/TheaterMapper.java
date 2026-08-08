package Zedd.movie.models.theater;

import Zedd.movie.models.theater.req.CreateTheaterRequest;
import Zedd.movie.models.theater.req.UpdateTheaterRequest;
import Zedd.movie.models.theater.res.TheaterResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TheaterMapper {

  public Theater toTheater(CreateTheaterRequest request) {
    return Theater.builder()
        .name(request.getName())
        .location(request.getLocation())
        .totalRows(request.getTotalRows())
        .totalColumns(request.getTotalColumns())
        .isActive(
            Objects.nonNull(request.getIsActive())
                ? request.getIsActive()
                : true
        )
        .build();
  }

  public void updateTheater(Theater theater, UpdateTheaterRequest request) {

    if (Objects.nonNull(request.getName())) {
      theater.setName(request.getName());
    }

    if (Objects.nonNull(request.getLocation())) {
      theater.setLocation(request.getLocation());
    }

    if (Objects.nonNull(request.getTotalRows())) {
      theater.setTotalRows(request.getTotalRows());
    }

    if (Objects.nonNull(request.getTotalColumns())) {
      theater.setTotalColumns(request.getTotalColumns());
    }

    if (Objects.nonNull(request.getIsActive())) {
      theater.setIsActive(request.getIsActive());
    }
  }

  public TheaterResponse toTheaterResponse(Theater theater) {
    return TheaterResponse.builder()
        .id(theater.getId())
        .name(theater.getName())
        .location(theater.getLocation())
        .totalRows(theater.getTotalRows())
        .totalColumns(theater.getTotalColumns())
        .isActive(theater.getIsActive())
        .createdDate(theater.getCreatedDate())
        .lastModifiedDate(theater.getLastModifiedDate())
        .build();
  }
}
