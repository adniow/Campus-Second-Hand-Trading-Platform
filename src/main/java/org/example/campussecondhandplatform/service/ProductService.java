package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.ProductDTO;
import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.entity.ProductFavorite;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.ProductFavoriteRepository;
import org.example.campussecondhandplatform.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductFavoriteRepository productFavoriteRepository;
    private final RedisService redisService;

    /**
     * 发布商品
     */
    @Transactional
    public Product publishProduct(ProductDTO productDTO, Long userId) {
        Product product = new Product();
        product.setUserId(userId);
        product.setCategoryId(productDTO.getCategoryId().intValue());
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setOriginalPrice(productDTO.getOriginalPrice());
        product.setImages(productDTO.getImages() != null ? productDTO.getImages().toString() : "[]");
        product.setCondition(productDTO.getCondition() != null ? productDTO.getCondition() : 1);
        product.setTradeType(productDTO.getTradeType() != null ? productDTO.getTradeType() : 1);
        product.setStatus(0); // 待审核
        product.setViewCount(0);
        product.setFavoriteCount(0);
        product.setIsHot(0);

        Product savedProduct = productRepository.save(product);
        log.info("用户{}发布了商品: {}", userId, savedProduct.getName());
        return savedProduct;
    }

    /**
     * 获取热门商品（从Redis缓存）
     */
    public List<Product> getHotProducts(Integer categoryId, int limit) {
        String cacheKey = categoryId != null ? "category_" + categoryId : "all";

        // 尝试从Redis获取
        List<Object> cachedProducts = redisService.getHotProducts(cacheKey);
        if (cachedProducts != null && !cachedProducts.isEmpty()) {
            return cachedProducts.stream()
                    .map(obj -> (Product) obj)
                    .collect(Collectors.toList());
        }

        // Redis中没有，从数据库查询
        List<Product> products;
        if (categoryId != null) {
            products = productRepository.findByCategoryIdAndStatusOrderByViewCountDesc(
                    categoryId, 1, Pageable.ofSize(limit)).getContent();
        } else {
            products = productRepository.findByStatusOrderByViewCountDesc(1, Pageable.ofSize(limit)).getContent();
        }

        // 缓存到Redis
        redisService.cacheHotProducts(cacheKey, products.stream().map(p -> (Object) p).collect(Collectors.toList()));

        return products;
    }

    /**
     * 获取最新商品
     */
    public List<Product> getLatestProducts(Integer categoryId, int limit) {
        List<Product> products;
        if (categoryId != null) {
            products = productRepository.findByCategoryIdAndStatusOrderByCreatedAtDesc(
                    categoryId, 1, Pageable.ofSize(limit)).getContent();
        } else {
            products = productRepository.findByStatusOrderByCreatedAtDesc(1, Pageable.ofSize(limit)).getContent();
        }
        return products;
    }

    /**
     * 商品搜索
     */
    public Page<Product> searchProducts(String keyword, Integer categoryId,
                                        Double minPrice, Double maxPrice,
                                        Integer condition, Pageable pageable) {

        // 生成缓存key
        String cacheKey = generateSearchCacheKey(keyword, categoryId, minPrice, maxPrice, condition, pageable);

        // 尝试从Redis获取
        List<Object> cachedResults = redisService.getSearchResult(cacheKey);
        if (cachedResults != null && !cachedResults.isEmpty()) {
            List<Product> products = cachedResults.stream()
                    .map(obj -> (Product) obj)
                    .collect(Collectors.toList());
            return new PageImpl<>(products, pageable, products.size());
        }

        // 实际搜索逻辑
        Page<Product> products = productRepository.searchProducts(
                keyword, categoryId,
                minPrice != null ? new BigDecimal(minPrice.toString()) : null,
                maxPrice != null ? new BigDecimal(maxPrice.toString()) : null,
                condition, pageable);

        // 缓存结果
        redisService.cacheSearchResult(cacheKey, products.getContent().stream()
                .map(p -> (Object) p).collect(Collectors.toList()));

        return products;
    }

    /**
     * 获取商品详情
     */
    @Transactional
    public Product getProductDetail(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        // 增加浏览量
        product.setViewCount(product.getViewCount() + 1);
        productRepository.save(product);

        // 缓存浏览量到Redis
        redisService.incrementProductView(productId);

        // 如果是登录用户，检查是否已收藏
        if (userId != null) {
            boolean isFavorited = productFavoriteRepository.existsByUserIdAndProductId(userId, productId);
            product.setFavorited(isFavorited);
        }

        return product;
    }

    /**
     * 收藏/取消收藏商品
     */
    @Transactional
    public Map<String, Object> toggleFavorite(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        Optional<ProductFavorite> favoriteOpt = productFavoriteRepository.findByUserIdAndProductId(userId, productId);

        Map<String, Object> result = new HashMap<>();

        if (favoriteOpt.isPresent()) {
            // 取消收藏
            productFavoriteRepository.delete(favoriteOpt.get());
            product.setFavoriteCount(product.getFavoriteCount() - 1);
            result.put("action", "unfavorite");
            result.put("message", "已取消收藏");
        } else {
            // 添加收藏
            ProductFavorite newFavorite = new ProductFavorite();
            newFavorite.setUserId(userId);
            newFavorite.setProductId(productId);
            newFavorite.setCreatedAt(LocalDateTime.now());
            productFavoriteRepository.save(newFavorite);

            product.setFavoriteCount(product.getFavoriteCount() + 1);
            result.put("action", "favorite");
            result.put("message", "收藏成功");
        }

        productRepository.save(product);

        // 清除用户收藏缓存
        redisService.delete("user:favorite:" + userId);

        result.put("favoriteCount", product.getFavoriteCount());
        return result;
    }

    /**
     * 检查是否已收藏
     */
    public boolean isFavorited(Long userId, Long productId) {
        if (userId == null) {
            return false;
        }
        return productFavoriteRepository.existsByUserIdAndProductId(userId, productId);
    }

    /**
     * 获取用户收藏的商品
     */
    public Page<Product> getUserFavorites(Long userId, Pageable pageable) {
        return productFavoriteRepository.findProductsByUserId(userId, pageable);
    }

    /**
     * 获取用户发布的商品
     */
    public Page<Product> getUserProducts(Long userId, Pageable pageable) {
        return productRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 更新商品信息
     */
    @Transactional
    public Product updateProduct(Long productId, Long userId, ProductDTO productDTO) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        // 检查权限
        if (!product.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此商品");
        }

        // 检查商品状态
        if (product.getStatus() == 2) { // 已售出
            throw new BusinessException("已售出的商品不能修改");
        }

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setOriginalPrice(productDTO.getOriginalPrice());
        product.setImages(productDTO.getImages() != null ? productDTO.getImages().toString() : "[]");
        product.setCondition(productDTO.getCondition());
        product.setTradeType(productDTO.getTradeType());

        // 修改后需要重新审核
        if (product.getStatus() == 1) {
            product.setStatus(0);
        }

        Product updatedProduct = productRepository.save(product);

        // 清除相关缓存
        clearProductCache(product.getCategoryId());

        return updatedProduct;
    }

    /**
     * 下架商品
     */
    @Transactional
    public void takeOffProduct(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (!product.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此商品");
        }

        product.setStatus(3); // 已下架
        productRepository.save(product);

        // 清除相关缓存
        clearProductCache(product.getCategoryId());
    }

    /**
     * 删除商品
     */
    @Transactional
    public void deleteProduct(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (!product.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此商品");
        }

        // 检查是否有未完成的订单
        if (product.getStatus() == 1 || product.getStatus() == 0) {
            productRepository.delete(product);

            // 清除相关缓存
            clearProductCache(product.getCategoryId());
        } else {
            throw new BusinessException("此商品存在未完成交易，不能删除");
        }
    }

    /**
     * 管理员审核商品
     */
    @Transactional
    public void auditProduct(Long productId, Integer status, String reason) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (status == 1) { // 通过
            product.setStatus(1);
            product.setAuditReason(null);
        } else { // 拒绝
            product.setStatus(4);
            product.setAuditReason(reason);
        }

        productRepository.save(product);

        // 清除相关缓存
        clearProductCache(product.getCategoryId());
    }

    /**
     * 获取待审核商品列表
     */
    public Page<Product> getPendingProducts(Pageable pageable) {
        return productRepository.findByStatusOrderByCreatedAtAsc(0, pageable);
    }

    /**
     * 清除商品相关缓存
     */
    private void clearProductCache(Integer categoryId) {
        redisService.clearPattern("product:hot:*");
        redisService.clearPattern("search:result:*");
    }

    /**
     * 生成搜索缓存key
     */
    private String generateSearchCacheKey(String keyword, Integer categoryId,
                                          Double minPrice, Double maxPrice,
                                          Integer condition, Pageable pageable) {
        return String.format("search:%s:%d:%.2f:%.2f:%d:%d:%d",
                keyword != null ? keyword : "",
                categoryId != null ? categoryId : 0,
                minPrice != null ? minPrice : 0.0,
                maxPrice != null ? maxPrice : 999999.0,
                condition != null ? condition : 0,
                pageable.getPageNumber(),
                pageable.getPageSize());
    }
}