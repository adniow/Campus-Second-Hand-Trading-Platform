package org.example.campussecondhandplatform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String TOKEN_PREFIX = "token:";
    private static final String PRODUCT_HOT_PREFIX = "product:hot:";
    private static final String PRODUCT_VIEW_PREFIX = "product:view:";
    public static final String USER_FAVORITE_PREFIX = "user:favorite:";
    private static final String SEARCH_RESULT_PREFIX = "search:result:";
    public static final String CHAT_SESSION_PREFIX = "chat:session:";
    private static final String RATE_LIMIT_PREFIX = "rate:limit:";
    private static final long TOKEN_EXPIRE_TIME = 24; // 小时
    private static final long PRODUCT_CACHE_TIME = 30; // 分钟
    private static final long SEARCH_CACHE_TIME = 10; // 分钟

    /**
     * Token管理
     */
    public void saveToken(String token, Long userId) {
        String key = TOKEN_PREFIX + token;
        redisTemplate.opsForValue().set(key, userId, TOKEN_EXPIRE_TIME, TimeUnit.HOURS);
    }

    public Long getUserIdByToken(String token) {
        String key = TOKEN_PREFIX + token;
        Object userId = redisTemplate.opsForValue().get(key);
        return userId != null ? Long.valueOf(userId.toString()) : null;
    }

    public void deleteToken(String token) {
        String key = TOKEN_PREFIX + token;
        redisTemplate.delete(key);
    }

    /**
     * 商品缓存管理
     */
    public void cacheHotProducts(String category, List<Object> products) {
        String key = PRODUCT_HOT_PREFIX + category;
        redisTemplate.opsForValue().set(key, products, PRODUCT_CACHE_TIME, TimeUnit.MINUTES);
    }

    @SuppressWarnings("unchecked")
    public List<Object> getHotProducts(String category) {
        String key = PRODUCT_HOT_PREFIX + category;
        return (List<Object>) redisTemplate.opsForValue().get(key);
    }

    public void incrementProductView(Long productId) {
        String key = PRODUCT_VIEW_PREFIX + productId;
        redisTemplate.opsForValue().increment(key, 1);
        redisTemplate.expire(key, 7, TimeUnit.DAYS);
    }

    public Long getProductViewCount(Long productId) {
        String key = PRODUCT_VIEW_PREFIX + productId;
        Object count = redisTemplate.opsForValue().get(key);
        return count != null ? Long.valueOf(count.toString()) : 0L;
    }

    /**
     * 用户收藏缓存
     */
    public void cacheUserFavorites(Long userId, Set<Long> productIds) {
        String key = USER_FAVORITE_PREFIX + userId;
        redisTemplate.opsForSet().add(key, productIds.toArray());
        redisTemplate.expire(key, 1, TimeUnit.HOURS);
    }

    public Set<Object> getUserFavorites(Long userId) {
        String key = USER_FAVORITE_PREFIX + userId;
        return redisTemplate.opsForSet().members(key);
    }

    public Boolean isProductFavorited(Long userId, Long productId) {
        String key = USER_FAVORITE_PREFIX + userId;
        return redisTemplate.opsForSet().isMember(key, productId);
    }

    /**
     * 搜索结果缓存
     */
    public void cacheSearchResult(String searchKey, List<Object> results) {
        String key = SEARCH_RESULT_PREFIX + searchKey;
        redisTemplate.opsForValue().set(key, results, SEARCH_CACHE_TIME, TimeUnit.MINUTES);
    }

    @SuppressWarnings("unchecked")
    public List<Object> getSearchResult(String searchKey) {
        String key = SEARCH_RESULT_PREFIX + searchKey;
        return (List<Object>) redisTemplate.opsForValue().get(key);
    }

    /**
     * 聊天会话缓存
     */
    public void cacheChatSession(String sessionId, Map<String, Object> sessionInfo) {
        String key = CHAT_SESSION_PREFIX + sessionId;
        redisTemplate.opsForValue().set(key, sessionInfo, 30, TimeUnit.DAYS);
    }

    public Map<String, Object> getChatSession(String sessionId) {
        String key = CHAT_SESSION_PREFIX + sessionId;
        return (Map<String, Object>) redisTemplate.opsForValue().get(key);
    }

    /**
     * 限流功能
     */
    public Boolean isRateLimited(String key, int maxRequests, long timeWindowSeconds) {
        String redisKey = RATE_LIMIT_PREFIX + key;
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();

        Long currentCount = operations.increment(redisKey, 1);
        if (currentCount == 1) {
            redisTemplate.expire(redisKey, timeWindowSeconds, TimeUnit.SECONDS);
        }

        return currentCount > maxRequests;
    }

    /**
     * 通用缓存方法
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 缓存清理
     */
    public void clearAllCache() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public void clearPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}