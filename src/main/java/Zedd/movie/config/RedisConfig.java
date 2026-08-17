package Zedd.movie.config;

import Zedd.movie.models.reservation.event.SeatEventListener;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
@RequiredArgsConstructor
public class RedisConfig {

  private final SeatEventListener seatEventListener;

  @Bean
  public RedisMessageListenerContainer redisContainer(RedisConnectionFactory connectionFactory) {

    RedisMessageListenerContainer container = new RedisMessageListenerContainer();
    container.setConnectionFactory(connectionFactory);
    container.addMessageListener(seatEventListener, new ChannelTopic("movie:seat-events"));
    return container;
  }
}
