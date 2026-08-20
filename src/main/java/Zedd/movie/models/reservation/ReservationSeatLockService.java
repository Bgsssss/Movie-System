package Zedd.movie.models.reservation;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class ReservationSeatLockService {
  private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

  private static final String UNLOCK_SCRIPT =
      "if redis.call('get', KEYS[1]) == ARGV[1] then " +
          "  return redis.call('del', KEYS[1]) " +
          "else " +
          "  return 0 " +
          "end";

  private final StringRedisTemplate redisTemplate;
  private final DefaultRedisScript<Long> unlockScript = new DefaultRedisScript<>(UNLOCK_SCRIPT, Long.class);

  public boolean lockSeat(Long showtimeId, Long seatId, Long userId) {

    String key = buildKey(showtimeId, seatId);

    Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(userId), LOCK_DURATION);

    return Boolean.TRUE.equals(locked);
  }

  public void unlockSeat(Long showtimeId, Long seatId, Long userId) {
    String key = buildKey(showtimeId, seatId);
    redisTemplate.execute(unlockScript, Collections.singletonList(key), String.valueOf(userId));
  }
  private String buildKey(Long showtimeId, Long seatId) {
    return "reservation-seat-lock:" + showtimeId + ":" + seatId;
  }
}