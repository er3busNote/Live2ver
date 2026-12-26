package com.live2ver.web.common.config;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisStateService {
    private static final Logger log = LoggerFactory.getLogger(RedisStateService.class);
    private final Optional<StringRedisTemplate> redisTemplate;

    public RedisStateService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = Optional.ofNullable(redisTemplate);
    }

    public long getViewerCount(Long roomId) {
        return redisTemplate.map(rt -> {
            try {
                String value = rt.opsForValue().get(viewerKey(roomId));
                return value == null ? 0L : Long.parseLong(value);
            } catch (RuntimeException ex) {
                log.warn("Failed to read viewer count from Redis for room {}", roomId, ex);
                return 0L;
            }
        }).orElse(0L);
    }

    public long incrementViewer(Long roomId) {
        return redisTemplate.map(rt -> {
            try {
                Long val = rt.opsForValue().increment(viewerKey(roomId));
                return val == null ? 0L : Math.max(0L, val);
            } catch (RuntimeException ex) {
                log.warn("Failed to increment viewer count for room {}", roomId, ex);
                return 0L;
            }
        }).orElse(0L);
    }

    public long decrementViewer(Long roomId) {
        return redisTemplate.map(rt -> {
            try {
                Long val = rt.opsForValue().decrement(viewerKey(roomId));
                if (val == null || val < 0L) {
                    rt.opsForValue().set(viewerKey(roomId), "0");
                    return 0L;
                }
                return val;
            } catch (RuntimeException ex) {
                log.warn("Failed to decrement viewer count for room {}", roomId, ex);
                return 0L;
            }
        }).orElse(0L);
    }

    public void clearViewerCount(Long roomId) {
        redisTemplate.ifPresent(rt -> {
            try {
                rt.delete(viewerKey(roomId));
            } catch (RuntimeException ex) {
                log.warn("Failed to clear viewer count for room {}", roomId, ex);
            }
        });
    }

    private String viewerKey(Long roomId) {
        return "live:viewers:" + roomId;
    }
}
