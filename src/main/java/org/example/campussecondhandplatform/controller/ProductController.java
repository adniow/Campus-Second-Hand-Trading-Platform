package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.dto.ProductDTO;
import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.service.ProductService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 获取商品详情
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id, @RequestAttribute(required = false) Long userId) {
        log.info("获取商品详情, productId: {}, userId: {}", id, userId);
        try {
            Product product = productService.getProductDetail(id, userId);
            return Result.success(product);
        } catch (Exception e) {
            log.error("获取商品详情失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 发布商品
     * POST /api/products
     */
    @PostMapping
    public Result<Product> publishProduct(@RequestBody ProductDTO productDTO, @RequestAttribute Long userId) {
        log.info("用户 {} 发布商品: {}", userId, productDTO.getName());
        try {
            Product product = productService.publishProduct(productDTO, userId);
            return Result.success(product);
        } catch (Exception e) {
            log.error("发布商品失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 商品搜索
     * GET /api/products/search
     */
    @GetMapping("/search")
    public Result<?> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer condition,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("商品搜索: keyword={}, categoryId={}, page={}, size={}", keyword, categoryId, page, size);

        try {
            Sort sortObj = Sort.by(Sort.Direction.DESC, "createdAt");
            if ("price_asc".equals(sort)) {
                sortObj = Sort.by(Sort.Direction.ASC, "price");
            } else if ("price_desc".equals(sort)) {
                sortObj = Sort.by(Sort.Direction.DESC, "price");
            } else if ("view_count".equals(sort)) {
                sortObj = Sort.by(Sort.Direction.DESC, "viewCount");
            }

            Pageable pageable = PageRequest.of(page, size, sortObj);

            var products = productService.searchProducts(keyword, categoryId, minPrice, maxPrice, condition, pageable);

            Map<String, Object> result = Map.of(
                    "content", products.getContent(),
                    "totalElements", products.getTotalElements(),
                    "totalPages", products.getTotalPages(),
                    "currentPage", products.getNumber(),
                    "pageSize", products.getSize()
            );

            return Result.success(result);
        } catch (Exception e) {
            log.error("商品搜索失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 获取热门商品
     * GET /api/products/hot
     */
    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "8") int limit) {
        log.info("获取热门商品, categoryId: {}, limit: {}", categoryId, limit);
        try {
            List<Product> products = productService.getHotProducts(categoryId, limit);
            return Result.success(products);
        } catch (Exception e) {
            log.error("获取热门商品失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 获取最新商品
     * GET /api/products/latest
     */
    @GetMapping("/latest")
    public Result<List<Product>> getLatestProducts(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "8") int limit) {
        log.info("获取最新商品, categoryId: {}, limit: {}", categoryId, limit);
        try {
            List<Product> products = productService.getLatestProducts(categoryId, limit);
            return Result.success(products);
        } catch (Exception e) {
            log.error("获取最新商品失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 获取用户发布的商品
     * GET /api/products/my
     */
    @GetMapping("/my")
    public Result<?> getUserProducts(
            @RequestAttribute Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("获取用户 {} 发布的商品", userId);
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            var products = productService.getUserProducts(userId, pageable);

            Map<String, Object> result = Map.of(
                    "content", products.getContent(),
                    "totalElements", products.getTotalElements(),
                    "totalPages", products.getTotalPages(),
                    "currentPage", products.getNumber(),
                    "pageSize", products.getSize()
            );

            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户商品失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 更新商品
     * PUT /api/products/{id}
     */
    @PutMapping("/{id}")
    public Result<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDTO productDTO,
            @RequestAttribute Long userId) {
        log.info("用户 {} 更新商品 {}", userId, id);
        try {
            Product product = productService.updateProduct(id, userId, productDTO);
            return Result.success(product);
        } catch (Exception e) {
            log.error("更新商品失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 下架商品
     * POST /api/products/{id}/take-off
     */
    @PostMapping("/{id}/take-off")
    public Result<String> takeOffProduct(@PathVariable Long id, @RequestAttribute Long userId) {
        log.info("用户 {} 下架商品 {}", userId, id);
        try {
            productService.takeOffProduct(id, userId);
            return Result.success("商品已下架");
        } catch (Exception e) {
            log.error("下架商品失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除商品
     * DELETE /api/products/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteProduct(@PathVariable Long id, @RequestAttribute Long userId) {
        log.info("用户 {} 删除商品 {}", userId, id);
        try {
            productService.deleteProduct(id, userId);
            return Result.success("商品已删除");
        } catch (Exception e) {
            log.error("删除商品失败", e);
            return Result.error(e.getMessage());
        }
    }

    // ==================== 收藏功能 ====================

    /**
     * 切换收藏状态（添加或取消）
     * POST /api/products/{id}/favorite
     */
    @PostMapping("/{id}/favorite")
    public Result<Map<String, Object>> toggleFavorite(@PathVariable Long id, @RequestAttribute Long userId) {
        log.info("用户{}切换收藏商品{}", userId, id);
        try {
            Map<String, Object> result = productService.toggleFavorite(userId, id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("操作收藏失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查是否已收藏
     * GET /api/products/{id}/favorite/status
     */
    @GetMapping("/{id}/favorite/status")
    public Result<Boolean> checkFavorite(@PathVariable Long id, @RequestAttribute Long userId) {
        log.info("检查收藏状态, userId={}, productId={}", userId, id);
        try {
            boolean isFavorited = productService.isFavorited(userId, id);
            return Result.success(isFavorited);
        } catch (Exception e) {
            log.error("检查收藏状态失败", e);
            return Result.success(false);
        }
    }
}