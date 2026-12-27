package com.verification;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class RedisIntegrationTests {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void writeReadExpireAndDeleteKey() throws InterruptedException {
        String key = "it:verification-service:" + UUID.randomUUID();
        String expiringKey = "it:verification-service:ttl:" + UUID.randomUUID();

        try {
            stringRedisTemplate.opsForValue().set(key, "ok");
            assertThat(stringRedisTemplate.opsForValue().get(key)).isEqualTo("ok");

            stringRedisTemplate.opsForValue().set(expiringKey, "temp", Duration.ofSeconds(1));
            assertThat(stringRedisTemplate.opsForValue().get(expiringKey)).isEqualTo("temp");
            Long ttlMillis = stringRedisTemplate.getExpire(expiringKey, TimeUnit.MILLISECONDS);
            assertThat(ttlMillis).isNotNull().isPositive();

            Thread.sleep(1200);
            assertThat(stringRedisTemplate.opsForValue().get(expiringKey)).isNull();

            assertThat(stringRedisTemplate.delete(key)).isTrue();
            assertThat(stringRedisTemplate.opsForValue().get(key)).isNull();
        } finally {
            stringRedisTemplate.delete(key);
            stringRedisTemplate.delete(expiringKey);
        }
    }
}
