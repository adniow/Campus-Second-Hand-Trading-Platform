package org.example.campussecondhandplatform.service;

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
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final ProductFavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;

    /**
     * 添加收藏
     */
    @Transactional
    public void addFavorite(Long userId, Long productId) {
        // 检查商品是否存在且状态正常
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (product.getStatus() != 1) {
            throw new BusinessException("商品已下架");
        }

        // 检查是否已收藏
        if (favoriteRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new BusinessException("已经收藏过该商品");
        }

        // 不能收藏自己的商品
        if (product.getUserId().equals(userId)) {
            throw new BusinessException("不能收藏自己的商品");
        }

        // 创建收藏记录
        ProductFavorite favorite = new ProductFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreatedAt(LocalDateTime.now());

        favoriteRepository.save(favorite);

        // 更新商品的收藏数
        product.setFavoriteCount(product.getFavoriteCount() + 1);
        productRepository.save(product);

        log.info("用户{}收藏商品{}成功", userId, productId);
    }

    /**
     * 取消收藏
     */
    @Transactional
    public void removeFavorite(Long userId, Long productId) {
        ProductFavorite favorite = favoriteRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new BusinessException("未收藏该商品"));

        favoriteRepository.delete(favorite);

        // 更新商品的收藏数
        productRepository.findById(productId).ifPresent(product -> {
            product.setFavoriteCount(Math.max(0, product.getFavoriteCount() - 1));
            productRepository.save(product);
        });

        log.info("用户{}取消收藏商品{}成功", userId, productId);
    }

    /**
     * 检查是否已收藏
     */
    public boolean isFavorited(Long userId, Long productId) {
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }

    /**
     * 获取用户收藏的商品列表
     */
    public List<Product> getUserFavorites(Long userId) {
        List<ProductFavorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return favorites.stream()
                .map(f -> productRepository.findById(f.getProductId()).orElse(null))
                .filter(p -> p != null && p.getStatus() == 1)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户收藏的商品列表（分页）
     */
    public Page<Product> getUserFavorites(Long userId, Pageable pageable) {
        Page<Product> products = favoriteRepository.findProductsByUserId(userId, pageable);

        // 过滤掉已下架或删除的商品
        List<Product> validProducts = products.getContent().stream()
                .filter(p -> p != null && p.getStatus() == 1)
                .collect(Collectors.toList());

        return new PageImpl<>(validProducts, pageable, products.getTotalElements());
    }
}