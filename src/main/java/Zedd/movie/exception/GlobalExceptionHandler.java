package Zedd.movie.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
    ErrorCode errorCode = ex.getErrorCode();
    log.warn("BusinessException: {} - {}", errorCode.getCode(), ex.getMessage());

    return ResponseEntity
        .status(errorCode.getStatus())
        .body(ErrorResponse.of(errorCode, ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
    Map<String, List<String>> fieldErrors = new HashMap<>();
    for (FieldError error : ex.getBindingResult().getFieldErrors()) {
      fieldErrors
          .computeIfAbsent(error.getField(), k -> new ArrayList<>())
          .add(error.getDefaultMessage());
    }

    Map<String, Object> body = new HashMap<>();
    body.put("code", "VALIDATION_ERROR");
    body.put("status", HttpStatus.BAD_REQUEST.value());
    body.put("timestamp", LocalDateTime.now());
    body.put("errors", fieldErrors);

    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<ErrorResponse> handleBadCredentials(
      BadCredentialsException ex
  ) {
    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(ErrorResponse.of(
            ErrorCode.BAD_CREDENTIALS,
            "Invalid email or password"
        ));
  }

  @ExceptionHandler(AuthorizationDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAuthorizationDenied(
      AuthorizationDeniedException ex) {

    log.warn("Authorization denied: {}", ex.getMessage());

    return ResponseEntity
        .status(HttpStatus.FORBIDDEN)
        .body(ErrorResponse.of(
            ErrorCode.FORBIDDEN,
            "Access Denied"
        ));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleMalformedJson(HttpMessageNotReadableException ex) {
    ErrorResponse error = new ErrorResponse(
        "INVALID_REQUEST_BODY",
        "Request body is invalid or incomplete",
        HttpStatus.BAD_REQUEST.value(),
        LocalDateTime.now()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
    log.error("Unhandled exception", ex);
    return ResponseEntity
        .status(ErrorCode.INTERNAL_EXCEPTION.getStatus())
        .body(ErrorResponse.of(ErrorCode.INTERNAL_EXCEPTION, ErrorCode.INTERNAL_EXCEPTION.getDefaultMessage()));
  }
}
