package Zedd.movie.models.reservation.event;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class SeatEventListener implements MessageListener {

  @Override
  public void onMessage(Message message, byte @Nullable [] pattern) {

    String event = new String(message.getBody(), StandardCharsets.UTF_8);
    log.info("Received seat event: {}", event);
  }
}
