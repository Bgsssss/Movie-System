package Zedd.movie.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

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
      UNAUTHORIZED),
  INVALID_CURRENT_PASSWORD("INVALID_CURRENT_PASSWORD", "The current password is incorrect", BAD_REQUEST),
  USER_NOT_FOUND("USER_NOT_FOUND", "User not found", NOT_FOUND),
  ACCOUNT_ALREADY_DEACTIVATED("ACCOUNT_ALREADY_DEACTIVATED", "Account has been deactivated", BAD_REQUEST),
  ACCOUNT_ALREADY_ACTIVE("ACCOUNT_ALREADY_ACTIVE", "Account has been active", BAD_REQUEST),
  BAD_CREDENTIALS("BAD_CREDENTIALS", "Username and / or password is incorrect", UNAUTHORIZED),
  INTERNAL_EXCEPTION("INTERNAL_EXCEPTION",
      "An internal exception occurred, please try again or contact the admin",
      HttpStatus.INTERNAL_SERVER_ERROR),
  USERNAME_NOT_FOUND("USERNAME_NOT_FOUND", "Cannot find user with the provided username", NOT_FOUND),
  CATEGORY_ALREADY_EXISTS_FOR_USER("CATEGORY_ALREADY_EXISTS_FOR_USER", "Category already exists for this user", CONFLICT),
  MOVIE_NOT_FOUND("MOVIE_NOT_FOUND", "Cannot find movies with this id {}", NOT_FOUND),
  THEATER_NOT_FOUND("THEATER_NOT_FOUND", "Cannot find theater with this id {}", NOT_FOUND),
  FORBIDDEN("FORBIDDEN", "You do not have permission to access this resource", HttpStatus.FORBIDDEN),
  SEAT_NOT_FOUND("SEAT_NOT_FOUND", "Seat not found", NOT_FOUND),
  SEAT_ALREADY_EXISTS("ERR_SEAT_EXIST","Seat already exists", CONFLICT),
  SHOWTIME_NOT_FOUND("SHOWTIME_NOT_FOUND", "Showtime not found", NOT_FOUND),
  INVALID_SHOWTIME_TIME("INVALID_SHOWTIME_TIME", "End time must be after start time", BAD_REQUEST),
  SHOWTIME_CONFLICT("SHOWTIME_CONFLICT", "Showtime conflicts with another schedule in this theater", CONFLICT)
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
