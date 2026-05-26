package org.example.campussecondhandplatform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @GetMapping
    public Map<String, Object> getCategories() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");

        List<Map<String, Object>> categories = new ArrayList<>();

        String[] names = {"数码电子", "书籍教材", "生活用品", "服饰鞋包", "体育器材", "其他"};
        for (int i = 0; i < names.length; i++) {
            Map<String, Object> category = new HashMap<>();
            category.put("id", i + 1);
            category.put("name", names[i]);
            category.put("parentId", 0);
            categories.add(category);
        }

        response.put("data", categories);
        return response;
    }
}