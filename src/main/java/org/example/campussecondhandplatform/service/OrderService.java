package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.entity.Order;
import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.OrderRepository;
import org.example.campussecondhandplatform.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * 创建订单
     */
    @Transactional
    public Order createOrder(Long buyerId, Long productId, String address, String contactPhone, Integer tradeType) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (product.getStatus() != 1) {
            throw new BusinessException("商品已下架");
        }

        if (product.getUserId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }

        String orderNo = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setAmount(product.getPrice());
        order.setStatus(0);
        order.setAddress(address);
        order.setContactPhone(contactPhone);
        order.setTradeType(tradeType);

        return orderRepository.save(order);
    }

    /**
     * 获取买家订单
     */
    public Page<Order> getBuyerOrders(Long buyerId, Integer status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findByBuyerIdAndStatusOrderByCreatedAtDesc(buyerId, status, pageable);
        }
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId, pageable);
    }

    /**
     * 获取卖家订单
     */
    public Page<Order> getSellerOrders(Long sellerId, Integer status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findBySellerIdAndStatusOrderByCreatedAtDesc(sellerId, status, pageable);
        }
        return orderRepository.findBySellerIdOrderByCreatedAtDesc(sellerId, pageable);
    }

    /**
     * 取消订单
     */
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作");
        }

        if (order.getStatus() != 0) {
            throw new BusinessException("当前订单状态无法取消");
        }

        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        orderRepository.save(order);
    }

    /**
     * 确认收货
     */
    @Transactional
    public void receiveOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作");
        }

        if (order.getStatus() != 2) {
            throw new BusinessException("当前订单状态无法确认收货");
        }

        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        orderRepository.save(order);

        // 更新商品状态为已售出
        Product product = productRepository.findById(order.getProductId()).orElse(null);
        if (product != null && product.getStatus() == 1) {
            product.setStatus(3);
            productRepository.save(product);
        }
    }

    /**
     * 获取所有订单（管理员用）
     */
    public Page<Order> getAllOrders(Integer status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            return orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
    }
}