package Zedd.movie.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Getter
public enum ErrorCode {

  EMAIL_ALREADY_EXISTS("ERR_EMAIL_EXISTS", "Email already exists", CONFLICT),
  PHONE_ALREADY_EXISTS("ERR_PHONE_EXISTS", "An account with this phone number already exists", CONFLICT),
  PASSWORD_MISMATCH("ERR_PASSWORD_MISMATCH", "The password and confirmation do not match", BAD_REQUEST),
  CHANGE_PASSWORD_MISMATCH("ERR_PASSWORD_MISMATCH", "New password and confirmation do not match", BAD_REQUEST),
  ERR_SENDING_ACTIVATION_EMAIL("ERR_SENDING_ACTIVATION_EMAIL",
      "An error occurred while sending the activation email",
      HttpStatus.INTERNAL_SERVER_ERROR),
  ERR_USER_DISABLED("ERR_USER_DISABLED",
      "User account is disabled, please activate your account or contact the administrator",
      HttpStatus.UNAUTHORIZED),
  INVALID_CURRENT_PASSWORD("INVALID_CURRENT_PASSWORD", "The current password is incorrect", BAD_REQUEST),
  USER_NOT_FOUND("USER_NOT_FOUND", "User not found", NOT_FOUND),
  ACCOUNT_ALREADY_DEACTIVATED("ACCOUNT_ALREADY_DEACTIVATED", "Account has been deactivated", BAD_REQUEST),
  ACCOUNT_ALREADY_ACTIVE("ACCOUNT_ALREADY_ACTIVE", "Account has been active", BAD_REQUEST),
  BAD_CREDENTIALS("BAD_CREDENTIALS", "Username and / or password is incorrect", HttpStatus.UNAUTHORIZED),
  INTERNAL_EXCEPTION("INTERNAL_EXCEPTION",
      "An internal exception occurred, please try again or contact the admin",
      HttpStatus.INTERNAL_SERVER_ERROR),
  UNAUTHORIZED("UNAUTHORIZED", "Authentication is required", HttpStatus.UNAUTHORIZED),
  USERNAME_NOT_FOUND("USERNAME_NOT_FOUND", "Cannot find user with the provided username", NOT_FOUND),
  INVALID_DATE_RANGE("INVALID_DATE_RANGE", "The start date must be before the end date ",HttpStatus.BAD_REQUEST),
  CATEGORY_ALREADY_EXISTS_FOR_USER("CATEGORY_ALREADY_EXISTS_FOR_USER", "Category already exists for this user", CONFLICT),
  MOVIE_NOT_FOUND("MOVIE_NOT_FOUND", "Cannot find movies with this id {}", NOT_FOUND),
  THEATER_NOT_FOUND("THEATER_NOT_FOUND", "Cannot find theater with this id {}", NOT_FOUND),
  FORBIDDEN("FORBIDDEN", "You do not have permission to access this resource", HttpStatus.FORBIDDEN),
  SEAT_NOT_FOUND("SEAT_NOT_FOUND", "Seat not found", NOT_FOUND),
  SEAT_ALREADY_EXISTS("ERR_SEAT_EXIST","Seat already exists", CONFLICT),
  SHOWTIME_NOT_FOUND("SHOWTIME_NOT_FOUND", "Showtime not found", NOT_FOUND),
  INVALID_SHOWTIME_TIME("INVALID_SHOWTIME_TIME", "End time must be after start time", BAD_REQUEST),
  SHOWTIME_CONFLICT("SHOWTIME_CONFLICT", "Showtime conflicts with another schedule in this theater", CONFLICT),
  SHOWTIME_NOT_AVAILABLE("SHOWTIME_NOT_AVAILABLE", "Showtime is not available", HttpStatus.BAD_REQUEST),
  SHOWTIME_ALREADY_STARTED("SHOWTIME_ALREADY_STARTED", "Showtime has already started", HttpStatus.BAD_REQUEST),
  SEAT_NOT_IN_THEATER("SEAT_NOT_IN_THEATER", "Seat does not belong to the showtime theater", HttpStatus.BAD_REQUEST),
  SEAT_ALREADY_LOCKED("SEAT_ALREADY_LOCKED", "One or more seats are currently reserved by another user", HttpStatus.CONFLICT),
  SEAT_ALREADY_RESERVED("SEAT_ALREADY_RESERVED", "One or more seats have already been reserved", HttpStatus.CONFLICT),
  DUPLICATE_SEAT("DUPLICATE_SEAT", "Duplicate seat is not allowed", HttpStatus.BAD_REQUEST),
  RESERVATION_NOT_FOUND("RESERVATION_NOT_FOUND", "Reservation not found", HttpStatus.NOT_FOUND),
  RESERVATION_CANNOT_BE_CANCELLED("RESERVATION_CANNOT_BE_CANCELLED", "Only pending reservations can be cancelled", HttpStatus.BAD_REQUEST),
  PAYMENT_NOT_FOUND("PAYMENT_NOT_FOUND", "Payment not found", NOT_FOUND),
  PAYMENT_INVALID_RESERVATION("PAYMENT_INVALID_RESERVATION", "Reservation cannot be paid", BAD_REQUEST),
  PAYMENT_ALREADY_PROCESSED("PAYMENT_ALREADY_PROCESSED", "Payment has already been processed", CONFLICT),
  RESERVATION_EXPIRED("RESERVATION_EXPIRED", "Reservation has expired", BAD_REQUEST),
  PAYMENT_ALREADY_EXISTS("PAYMENT_ALREADY_EXISTS", "Payment already exists for this reservation", CONFLICT)
  ;

  private final String code;
  private final String defaultMessage;
  private final HttpStatus status;

  ErrorCode(final String code,
            final String defaultMessage,
            final HttpStatus status) {
    this.code = code;
    this.defaultMessage = defaultMessage;
    this.status = status;
  }
}
