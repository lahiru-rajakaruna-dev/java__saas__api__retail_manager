package lahiru_rajakaruna.retail_manager.Config;

import io.lettuce.core.ReadFrom;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.AuthSession;
import org.springframework.boot.data.redis.autoconfigure.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, AuthSession> redisTemplate(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, AuthSession> template = new RedisTemplate<>();

        JacksonJsonRedisSerializer<AuthSession> sessionSerializer = new JacksonJsonRedisSerializer<>(
                AuthSession.class);

        template.setKeySerializer(RedisSerializer.string());
        template.setHashKeySerializer(RedisSerializer.string());

        template.setValueSerializer(sessionSerializer);
        template.setHashValueSerializer(sessionSerializer);
        
        template.setConnectionFactory(connectionFactory);
        return template;
    }

    @Bean
    public LettuceClientConfigurationBuilderCustomizer lettuceClientConfigBuilderCustomizer() {
        return (builder) -> builder.readFrom(ReadFrom.ANY_REPLICA);
    }
}
