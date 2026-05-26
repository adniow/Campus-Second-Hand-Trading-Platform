package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.entity.ProductFavorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductFavoriteRepository extends JpaRepository<ProductFavorite, Long> {

    Optional<ProductFavorite> findByUserIdAndProductId(Long userId, Long productId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    List<ProductFavorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    @Query("SELECT p FROM Product p WHERE p.id IN (SELECT f.productId FROM ProductFavorite f WHERE f.userId = :userId)")
    Page<Product> findProductsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(f) FROM ProductFavorite f WHERE f.productId = :productId")
    long countByProductId(@Param("productId") Long productId);

    void deleteByUserId(Long userId);
}