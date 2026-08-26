package Zedd.movie.models.payment.impl;

import Zedd.movie.enums.PaymentStatus;
import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.payment.Payment;
import Zedd.movie.models.payment.PaymentMapper;
import Zedd.movie.models.payment.PaymentRepository;
import Zedd.movie.models.payment.PaymentService;
import Zedd.movie.models.payment.req.CreatePaymentRequest;
import Zedd.movie.models.payment.res.PaymentResponse;
import Zedd.movie.models.reservation.Reservation;
import Zedd.movie.models.reservation.ReservationRepository;
import Zedd.movie.models.user.User;
import Zedd.movie.models.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

  private final PaymentRepository paymentRepository;
  private final ReservationRepository reservationRepository;
  private final UserRepository userRepository;
  private final PaymentMapper paymentMapper;

  @Override
  @Transactional
  public PaymentResponse createPayment(CreatePaymentRequest request) {
    User user = getCurrentUser();

    Reservation reservation = reservationRepository.findById(request.getReservationId())
        .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));

    validateReservation(reservation, user);

    boolean alreadyExists = paymentRepository.existsByReservationIdAndPaymentStatus(
        reservation.getId(), PaymentStatus.PENDING);

    if (alreadyExists) {
      throw new BusinessException(ErrorCode.PAYMENT_ALREADY_EXISTS);
    }

    Payment payment = new Payment();
    payment.setReservation(reservation);
    payment.setAmount(reservation.getTotalPrice());
    payment.setPaymentStatus(PaymentStatus.PENDING);

    Payment saved = paymentRepository.save(payment);

    return paymentMapper.toResponse(saved);
  }

  @Override
  @Transactional
  public PaymentResponse pay(Long paymentId) {
    User user = getCurrentUser();

    // Lock baris payment agar request pembayaran ganda tidak lolos bersamaan
    Payment payment = paymentRepository.findByIdForUpdate(paymentId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

    Reservation reservation = payment.getReservation();

    validateReservation(reservation, user);

    if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
      throw new BusinessException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
    }

    payment.setPaymentStatus(PaymentStatus.SUCCESS);
    payment.setPaidAt(LocalDateTime.now());

    reservation.setReservationStatus(ReservationStatus.CONFIRMED);

    paymentRepository.save(payment);
    reservationRepository.save(reservation);

    return paymentMapper.toResponse(payment);
  }

  private void validateReservation(Reservation reservation, User user) {
    if (!reservation.getUser().getId().equals(user.getId())) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    if (reservation.getReservationStatus() != ReservationStatus.PENDING) {
      throw new BusinessException(ErrorCode.PAYMENT_INVALID_RESERVATION);
    }

    if (reservation.getExpiresAt().isBefore(LocalDateTime.now())) {
      throw new BusinessException(ErrorCode.RESERVATION_EXPIRED);
    }
  }

  private User getCurrentUser() {

    String email = SecurityContextHolder.getContext()
        .getAuthentication()
        .getName();

    return userRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
  }
}
