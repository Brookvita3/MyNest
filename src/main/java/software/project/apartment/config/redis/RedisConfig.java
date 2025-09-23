package software.project.apartment.config.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.net.URI;
import java.net.URISyntaxException;

@Configuration
public class RedisConfig {

    @Value("${spring.redis.url}")
    private String redisUrl;

    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        try {
            URI redisUri = new URI(redisUrl);

            RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration();
            standaloneConfig.setHostName(redisUri.getHost());
            standaloneConfig.setPort(redisUri.getPort());

            if (redisUri.getUserInfo() != null) {
                String password = redisUri.getUserInfo().split(":", 2)[1];
                standaloneConfig.setPassword(password);
            }

            JedisClientConfiguration.JedisClientConfigurationBuilder jedisClientConfig = JedisClientConfiguration.builder();

            if ("rediss".equalsIgnoreCase(redisUri.getScheme())) {
                jedisClientConfig.useSsl();
            }

            return new JedisConnectionFactory(standaloneConfig, jedisClientConfig.build());
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure Redis", e);
        }
    }


    @Bean
    public RedisTemplate<String, String> redisTemplate(JedisConnectionFactory jedisConnectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        return template;
    }
}

