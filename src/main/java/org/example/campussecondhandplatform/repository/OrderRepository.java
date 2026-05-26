package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // ========== 买家查询 ==========
    Page<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
    Page<Order> findByBuyerIdAndStatusOrderByCreatedAtDesc(Long buyerId, Integer status, Pageable pageable);
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    // ========== 卖家查询 ==========
    Page<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);
    Page<Order> findBySellerIdAndStatusOrderByCreatedAtDesc(Long sellerId, Integer status, Pageable pageable);
    List<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    // ========== 管理员查询 ==========
    Page<Order> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // ========== 其他查询 ==========
    Order findByOrderNo(String orderNo);
    boolean existsByProductIdAndStatusNot(Long productId, Integer status);

    // ========== 统计查询 ==========
    @Query("SELECT COUNT(o) FROM Order o WHERE o.buyerId = :userId AND o.status = :status")
    Long countBuyerOrdersByStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.sellerId = :userId AND o.status = :status")
    Long countSellerOrdersByStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.buyerId = :userId")
    Long countByBuyerId(@Param("userId") Long userId);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.sellerId = :userId")
    Long countBySellerId(@Param("userId") Long userId);
}