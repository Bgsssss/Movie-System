package Zedd.movie.models.theater.impl;

import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.theater.*;
import Zedd.movie.models.theater.req.CreateTheaterRequest;
import Zedd.movie.models.theater.req.SearchTheaterRequest;
import Zedd.movie.models.theater.req.UpdateTheaterRequest;
import Zedd.movie.models.theater.res.TheaterResponse;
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
public class TheaterServiceImpl implements TheaterService {

  private final TheaterRespository theaterRespository;
  private final TheaterMapper theaterMapper;

  @Override
  @Transactional
  public TheaterResponse createTheater(CreateTheaterRequest request) {
    final Theater theater = this.theaterMapper.toTheater(request);
    final Theater saved = this.theaterRespository.save(theater);
    return this.theaterMapper.toTheaterResponse(saved);
  }

  @Override
  @Transactional
  public TheaterResponse updateTheater(Long theaterId, UpdateTheaterRequest request) {
    final Theater theater = this.theaterRespository.findById(theaterId)
        .orElseThrow(() -> new BusinessException(ErrorCode.THEATER_NOT_FOUND, theaterId));

    this.theaterMapper.updateTheater(theater, request);
    final Theater saved = this.theaterRespository.save(theater);
    return this.theaterMapper.toTheaterResponse(saved);
  }

  @Override
  public void deleteTheater(Long theaterId) {
    final Theater theater = this.theaterRespository.findById(theaterId)
        .orElseThrow(() -> new BusinessException(ErrorCode.THEATER_NOT_FOUND, theaterId));

    theater.setIsActive(false);
    this.theaterRespository.save(theater);
  }

  @Override
  @Transactional(readOnly = true)
  public TheaterResponse getTheaterById(Long theaterId) {
    final Theater theater = this.theaterRespository.findById(theaterId)
        .orElseThrow(() -> new BusinessException(ErrorCode.THEATER_NOT_FOUND, theaterId));
    return this.theaterMapper.toTheaterResponse(theater);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<TheaterResponse> searchTheaters(SearchTheaterRequest request) {
    Pageable pageable = PageRequest.of(
        request.getPage(),
        request.getSize(),
        Sort.by("name").ascending()
    );

    return this.theaterRespository.findAll(
        TheaterSpecification.filterBy(request),
        pageable
    ).map(theaterMapper::toTheaterResponse);
  }
}
