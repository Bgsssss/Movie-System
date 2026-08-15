package Zedd.movie.models.reservation;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class ReservationSeatLockService {
  private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

  private final StringRedisTemplate redisTemplate;

  public boolean lockSeat(Long showtimeId, Long seatId, Long userId) {

    String key = buildKey(showtimeId, seatId);

    Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(userId), LOCK_DURATION);

    return Boolean.TRUE.equals(locked);
  }

  public void unlockSeat(Long showtimeId, Long seatId, Long userId) {

    String key = buildKey(showtimeId, seatId);

    String owner = redisTemplate.opsForValue().get(key);

    if (String.valueOf(userId).equals(owner)) {
      redisTemplate.delete(key);
    }
  }

  private String buildKey(
      Long showtimeId,
      Long seatId
  ) {

    return "reservation-seat-lock:"
        + showtimeId
        + ":"
        + seatId;
  }
}