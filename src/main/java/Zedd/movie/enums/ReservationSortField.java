package Zedd.movie.enums;

import lombok.Getter;

@Getter
public enum ReservationSortField {
  CREATED_AT("createdAt"),
  TOTAL_PRICE("totalPrice"),
  EXPIRES_AT("expiresAt"),
  RESERVATION_STATUS("reservationStatus");

  private final String fieldName;

  ReservationSortField(String fieldName) {
    this.fieldName = fieldName;
  }

}
