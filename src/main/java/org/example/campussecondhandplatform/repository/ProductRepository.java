package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // 获取上架商品（status=1）
    Page<Product> findByStatus(Integer status, Pageable pageable);

    // 获取上架商品并按浏览量降序排序
    Page<Product> findByStatusOrderByViewCountDesc(Integer status, Pageable pageable);

    // 获取上架商品并按创建时间降序排序
    Page<Product> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);

    // 获取商品并按创建时间升序排序
    Page<Product> findByStatusOrderByCreatedAtAsc(Integer status, Pageable pageable);

    // 按名称搜索（模糊查询）
    Page<Product> findByNameContaining(String name, Pageable pageable);

    // 按分类获取上架商品
    Page<Product> findByCategoryIdAndStatus(Integer categoryId, Integer status, Pageable pageable);

    // 按分类获取上架商品并按浏览量降序排序
    Page<Product> findByCategoryIdAndStatusOrderByViewCountDesc(Integer categoryId, Integer status, Pageable pageable);

    // 按分类获取上架商品并按创建时间降序排序
    Page<Product> findByCategoryIdAndStatusOrderByCreatedAtDesc(Integer categoryId, Integer status, Pageable pageable);

    // 获取用户发布的商品
    Page<Product> findByUserIdAndStatus(Long userId, Integer status, Pageable pageable);

    // 获取用户发布的商品并按创建时间降序排序
    Page<Product> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 商品搜索（复杂查询）
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryId IS NULL OR p.categoryId = :categoryId) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:condition IS NULL OR p.condition = :condition) AND " +
           "p.status = 1")
    Page<Product> searchProducts(@Param("keyword") String keyword,
                                @Param("categoryId") Integer categoryId,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice,
                                @Param("condition") Integer condition,
                                Pageable pageable);
}