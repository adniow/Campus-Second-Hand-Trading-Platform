package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    Page<Evaluation> findByProductIdOrderByCreatedAtDesc(Long productId, Pageable pageable);

    Page<Evaluation> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);

    Page<Evaluation> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);

    boolean existsByOrderId(Long orderId);

    Long countByProductId(Long productId);

    Long countBySellerId(Long sellerId);

    @Query("SELECT AVG(e.rating) FROM Evaluation e WHERE e.productId = :productId")
    Double getAverageRatingByProductId(@Param("productId") Long productId);

    @Query("SELECT AVG(e.rating) FROM Evaluation e WHERE e.sellerId = :sellerId")
    Double getAverageRatingBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT e.rating, COUNT(e) FROM Evaluation e WHERE e.productId = :productId GROUP BY e.rating")
    List<Object[]> getRatingDistributionByProductId(@Param("productId") Long productId);

    @Query("SELECT e.rating, COUNT(e) FROM Evaluation e WHERE e.sellerId = :sellerId GROUP BY e.rating")
    List<Object[]> getRatingDistributionBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT e FROM Evaluation e ORDER BY e.createdAt DESC")
    List<Evaluation> findTopNByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT e.rating, COUNT(e) FROM Evaluation e WHERE e.productId = :productId GROUP BY e.rating")
    Map<Integer, Long> getRatingDistributionByProductIdAsMap(@Param("productId") Long productId);

    @Query("SELECT e.rating, COUNT(e) FROM Evaluation e WHERE e.sellerId = :sellerId GROUP BY e.rating")
    Map<Integer, Long> getRatingDistributionBySellerIdAsMap(@Param("sellerId") Long sellerId);
}