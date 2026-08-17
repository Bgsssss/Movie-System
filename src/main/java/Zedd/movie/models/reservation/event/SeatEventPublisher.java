package Zedd.movie.models.reservation.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeatEventPublisher {
  private static final String CHANNEL = "movie:seat-events";

  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;

  public void publish(SeatEvent event) {

    try {
      String message = objectMapper.writeValueAsString(event);

      redisTemplate.convertAndSend(CHANNEL, message);

    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to publish seat event", e);
    }
  }
}
