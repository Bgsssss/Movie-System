package Zedd.movie.models.seat.impl;

import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.seat.*;
import Zedd.movie.models.seat.req.CreateSeatRequest;
import Zedd.movie.models.seat.req.UpdateSeatRequest;
import Zedd.movie.models.seat.res.SeatResponse;
import Zedd.movie.models.theater.Theater;
import Zedd.movie.models.theater.TheaterRespository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

  private final SeatRepository seatRepository;
  private final TheaterRespository theaterRespository;
  private final SeatMapper seatMapper;

  @Override
  @Transactional
  public SeatResponse createSeat(Long theaterId, CreateSeatRequest request) {

    Theater theater = this.theaterRespository.findById(theaterId)
        .orElseThrow(() ->
            new BusinessException(
                ErrorCode.THEATER_NOT_FOUND,
                theaterId
            )
        );

    boolean exists =
        seatRepository.existsByTheaterIdAndRowLabelAndColumnNumber(
            theaterId,
            request.getRowLabel(),
            request.getColumnNumber()
        );

    if (exists) {
      throw new BusinessException(
          ErrorCode.SEAT_ALREADY_EXISTS
      );
    }

    Seat seat = seatMapper.toSeat(request);

    seat.setTheater(theater);
    seat.setRowLabel(request.getRowLabel());
    seat.setColumnNumber(request.getColumnNumber());
    seat.setSeatType(request.getSeatType());
    seat.setPriceModifier(request.getPriceModifier());

    Seat saved = seatRepository.save(seat);

    return seatMapper.toSeatResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SeatResponse> getSeatsByTheater(Long theaterId) {

    if (!this.theaterRespository.existsById(theaterId)) {
      throw new BusinessException(
          ErrorCode.THEATER_NOT_FOUND,
          theaterId
      );
    }

    return seatRepository.findAllByTheaterId(theaterId)
        .stream()
        .map(seatMapper::toSeatResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public SeatResponse getSeatById(Long theaterId, Long seatId) {

    if (!this.theaterRespository.existsById(theaterId)) {
      throw new BusinessException(
          ErrorCode.THEATER_NOT_FOUND,
          theaterId
      );
    }

    Seat seat = seatRepository.findById(seatId)
        .orElseThrow(() ->
            new BusinessException(
                ErrorCode.SEAT_NOT_FOUND,
                seatId
            )
        );

    if (!seat.getTheater().getId().equals(theaterId)) {
      throw new BusinessException(
          ErrorCode.SEAT_NOT_FOUND,
          seatId
      );
    }

    return seatMapper.toSeatResponse(seat);
  }

  @Override
  @Transactional
  public SeatResponse updateSeat(Long theaterId, Long seatId, UpdateSeatRequest request) {

    if (!this.theaterRespository.existsById(theaterId)) {
      throw new BusinessException(
          ErrorCode.THEATER_NOT_FOUND,
          theaterId
      );
    }

    Seat seat = seatRepository.findById(seatId)
        .orElseThrow(() ->
            new BusinessException(
                ErrorCode.SEAT_NOT_FOUND,
                seatId
            )
        );

    if (!seat.getTheater().getId().equals(theaterId)) {
      throw new BusinessException(
          ErrorCode.SEAT_NOT_FOUND,
          seatId
      );
    }

    String rowLabel = request.getRowLabel() != null
        ? request.getRowLabel()
        : seat.getRowLabel();

    Integer columnNumber = request.getColumnNumber() != null
        ? request.getColumnNumber()
        : seat.getColumnNumber();

    boolean exists =
        seatRepository
            .existsByTheaterIdAndRowLabelAndColumnNumberAndIdNot(
                theaterId,
                rowLabel,
                columnNumber,
                seatId
            );

    if (exists) {
      throw new BusinessException(
          ErrorCode.SEAT_ALREADY_EXISTS
      );
    }

    seatMapper.updateSeat(seat, request);

    Seat saved = seatRepository.save(seat);

    return seatMapper.toSeatResponse(saved);
  }

  @Override
  @Transactional
  public void deleteSeat(Long theaterId, Long seatId) {

    if (!this.theaterRespository.existsById(theaterId)) {
      throw new BusinessException(
          ErrorCode.THEATER_NOT_FOUND,
          theaterId
      );
    }

    Seat seat = seatRepository.findById(seatId)
        .orElseThrow(() ->
            new BusinessException(
                ErrorCode.SEAT_NOT_FOUND,
                seatId
            )
        );

    if (!seat.getTheater().getId().equals(theaterId)) {
      throw new BusinessException(
          ErrorCode.SEAT_NOT_FOUND,
          seatId
      );
    }

    seatRepository.delete(seat);
  }
}