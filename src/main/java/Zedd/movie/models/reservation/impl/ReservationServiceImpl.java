package Zedd.movie.models.reservation.impl;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.enums.ShowtimeStatus;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.reservation.*;
import Zedd.movie.models.reservation.event.SeatEvent;
import Zedd.movie.models.reservation.event.SeatEventPublisher;
import Zedd.movie.models.reservation.req.CreateReservationRequest;
import Zedd.movie.models.reservation.res.ReservationResponse;
import Zedd.movie.models.seat.Seat;
import Zedd.movie.models.seat.SeatRepository;
import Zedd.movie.models.showtimes.Showtime;
import Zedd.movie.models.showtimes.ShowtimeRepository;
import Zedd.movie.models.user.User;
import Zedd.movie.models.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

  private final ReservationRepository reservationRepository;

  private final ReservationMapper reservationMapper;

  private final ReservationSeatLockService seatLockService;

  private final SeatRepository seatRepository;

  private final ShowtimeRepository showtimeRepository;

  private final UserRepository userRepository;

  private final SeatEventPublisher seatEventPublisher;

  @Override
  @Transactional
  public ReservationResponse createReservation(CreateReservationRequest request) {

    User user = getCurrentUser();

    Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
            .orElseThrow(() -> new BusinessException(ErrorCode.SHOWTIME_NOT_FOUND));

    if (showtime.getStatus() != ShowtimeStatus.SCHEDULED) {
      throw new BusinessException(ErrorCode.SHOWTIME_NOT_AVAILABLE);
    }

    if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
      throw new BusinessException(ErrorCode.SHOWTIME_ALREADY_STARTED);
    }

    // Cegah duplicate seat
    if (request.getSeatIds().size() != request.getSeatIds().stream().distinct().count()) {
      throw new BusinessException(ErrorCode.DUPLICATE_SEAT);
    }

    List<Seat> seats = seatRepository.findAllById(request.getSeatIds());

    if (seats.size() != request.getSeatIds().size()) {
      throw new BusinessException(ErrorCode.SEAT_NOT_FOUND);
    }

    Long theaterId = showtime.getTheater().getId();

    boolean allInTheater = seats.stream()
        .allMatch(seat -> seat.getTheater().getId().equals(theaterId));

    if (!allInTheater) {
      throw new BusinessException(ErrorCode.SEAT_NOT_IN_THEATER);
    }

    List<Long> lockedSeats = new ArrayList<>();

    try {

      for (Seat seat : seats) {
        boolean locked = seatLockService.lockSeat(showtime.getId(), seat.getId(), user.getId());

        if (!locked) {
          throw new BusinessException(ErrorCode.SEAT_ALREADY_LOCKED);
        }

        lockedSeats.add(seat.getId());
      }

      List<Long> reservedSeatIds = reservationRepository.findReservedSeatIds(
          showtime.getId(),
          request.getSeatIds(),
          List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
      );

      if (!reservedSeatIds.isEmpty()) {
        throw new BusinessException(ErrorCode.SEAT_ALREADY_RESERVED);
      }

      Reservation reservation = Reservation.builder()
              .user(user)
              .showtime(showtime)
              .totalPrice(BigDecimal.ZERO)
              .reservationStatus(ReservationStatus.PENDING)
              .reservationSeats(new ArrayList<>())
              .build();

      BigDecimal totalPrice = BigDecimal.ZERO;

      for (Seat seat : seats) {

        BigDecimal price = showtime
            .getBasePrice()
            .multiply(seat.getPriceModifier());

        ReservationSeat reservationSeat = new ReservationSeat();

        reservationSeat.setReservation(reservation);
        reservationSeat.setSeat(seat);
        reservationSeat.setPrice(price);

        reservation.getReservationSeats().add(reservationSeat);

        totalPrice = totalPrice.add(price);
      }

      reservation.setTotalPrice(totalPrice);

      Reservation saved = reservationRepository.save(reservation);

      seatEventPublisher.publish(
          new SeatEvent(
              "SEAT_RESERVED",
              showtime.getId(),
              request.getSeatIds()
          ));

      return reservationMapper.toResponse(saved);

    } catch (RuntimeException ex) {

      for (Long seatId : lockedSeats) {
        seatLockService.unlockSeat(showtime.getId(), seatId, user.getId());
      }

      throw ex;
    }
  }

  @Override
  @Transactional(readOnly = true)
  public ReservationResponse getReservation(Long reservationId) {

    User user = getCurrentUser();

    Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));

    boolean isOwner = reservation.getUser().getId().equals(user.getId());

    boolean isAdmin = SecurityContextHolder.getContext()
        .getAuthentication()
        .getAuthorities()
        .stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_SUPER_ADMIN"));

    if (!isOwner && !isAdmin) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    return reservationMapper.toResponse(reservation);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ReservationResponse> getMyReservations(Pageable pageable) {

    User user = getCurrentUser();

    return reservationRepository
        .findAllByUserId(
            user.getId(),
            pageable
        ).map(reservationMapper::toResponse);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ReservationResponse> getAllReservations(Long userId, ReservationStatus status, Pageable pageable) {
    return reservationRepository
        .findAllForAdmin(userId, status, pageable)
        .map(reservationMapper::toResponse);
  }

  @Override
  @Transactional
  public void cancelReservation(Long reservationId) {

    User user = getCurrentUser();

    Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));

    if (!reservation.getUser().getId().equals(user.getId())) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    if (reservation.getReservationStatus() != ReservationStatus.PENDING) {
      throw new BusinessException(
          ErrorCode.RESERVATION_CANNOT_BE_CANCELLED
      );
    }

    reservation.setReservationStatus(ReservationStatus.CANCELLED);

    reservationRepository.save(reservation);

    // Lepaskan Redis lock
    for (ReservationSeat reservationSeat : reservation.getReservationSeats()) {

      seatLockService.unlockSeat(
          reservation.getShowtime().getId(),
          reservationSeat.getSeat().getId(),
          user.getId()
      );
    }

    List<Long> seatIds = reservation.getReservationSeats()
            .stream()
            .map(reservationSeat -> reservationSeat.getSeat().getId())
            .toList();

    seatEventPublisher.publish(
        new SeatEvent(
            "SEAT_RELEASED",
            reservation.getShowtime().getId(),
            seatIds
        )
    );
  }

  private User getCurrentUser() {

    String email = SecurityContextHolder.getContext()
        .getAuthentication()
        .getName();

    return userRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
  }
}