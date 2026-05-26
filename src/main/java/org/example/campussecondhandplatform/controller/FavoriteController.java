package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.service.FavoriteService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 获取我的收藏列表
     * GET /api/favorites
     */
    @GetMapping
    public Result<Page<Product>> getMyFavorites(@RequestAttribute Long userId,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        log.info("获取用户{}的收藏列表，页码: {}，大小: {}", userId, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> favorites = favoriteService.getUserFavorites(userId, pageable);
        return Result.success(favorites);
    }

    /**
     * 添加收藏
     * POST /api/favorites/{productId}
     */
    @PostMapping("/{productId}")
    public Result<String> addFavorite(@PathVariable Long productId, @RequestAttribute Long userId) {
        log.info("用户{}收藏商品{}", userId, productId);
        try {
            favoriteService.addFavorite(userId, productId);
            return Result.success("收藏成功");
        } catch (Exception e) {
            log.error("收藏失败", e);
            return Result.error("收藏失败: " + e.getMessage());
        }
    }

    /**
     * 取消收藏
     * DELETE /api/favorites/{productId}
     */
    @DeleteMapping("/{productId}")
    public Result<String> removeFavorite(@PathVariable Long productId, @RequestAttribute Long userId) {
        log.info("用户{}取消收藏商品{}", userId, productId);
        try {
            favoriteService.removeFavorite(userId, productId);
            return Result.success("取消收藏成功");
        } catch (Exception e) {
            log.error("取消收藏失败", e);
            return Result.error("取消收藏失败: " + e.getMessage());
        }
    }

    /**
     * 检查是否已收藏
     * GET /api/favorites/check/{productId}
     */
    @GetMapping("/check/{productId}")
    public Result<Boolean> checkFavorite(@PathVariable Long productId, @RequestAttribute Long userId) {
        log.info("检查用户{}是否收藏商品{}", userId, productId);
        boolean isFavorited = favoriteService.isFavorited(userId, productId);
        return Result.success(isFavorited);
    }
}