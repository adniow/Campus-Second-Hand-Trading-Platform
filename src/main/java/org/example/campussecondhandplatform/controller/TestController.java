package org.example.campussecondhandplatform.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        log.info("健康检查接口被调用");
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "服务正常");
        response.put("data", "OK");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/test")
    public Map<String, Object> test() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "测试接口正常");
        response.put("data", "Hello from test endpoint");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/hello")
    public Map<String, Object> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "Hello World");
        response.put("data", "欢迎来到校园二手交易平台");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/user/info")
    public Map<String, Object> testUserInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", 1L);
        userData.put("nickname", "测试用户");
        userData.put("avatar", "");
        userData.put("studentId", "2024001");
        userData.put("role", 0);
        response.put("data", userData);
        return response;
    }

    @GetMapping("/product/{id}")
    public Map<String, Object> testProductDetail(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        Map<String, Object> productData = new HashMap<>();
        productData.put("id", id);
        productData.put("name", "测试商品");
        productData.put("description", "这是一个测试商品");
        productData.put("price", 99.99);
        productData.put("image", "https://picsum.photos/300/300?random=" + id);
        productData.put("images", new String[]{"https://picsum.photos/300/300?random=" + id});
        productData.put("condition", 1);
        productData.put("tradeType", 1);
        productData.put("viewCount", 100);
        productData.put("location", "校园内");
        productData.put("categoryName", "数码产品");
        response.put("data", productData);
        return response;
    }
}