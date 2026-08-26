package Zedd.movie.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
    String code,
    String message,
    int status,
    LocalDateTime timestamp
) {
  public static ErrorResponse of(ErrorCode errorCode, String message) {
    return new ErrorResponse(
        errorCode.getCode(),
        message,
        errorCode.getStatus().value(),
        LocalDateTime.now()
    );
  }
}
