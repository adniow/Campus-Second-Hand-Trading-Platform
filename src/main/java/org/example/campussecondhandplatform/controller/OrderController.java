package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.entity.Order;
import org.example.campussecondhandplatform.service.OrderService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Order> createOrder(@RequestBody Map<String, Object> params, @RequestAttribute Long userId) {
        Long productId = Long.valueOf(params.get("productId").toString());
        String address = (String) params.get("address");
        String contactPhone = (String) params.get("contactPhone");
        Integer tradeType = params.get("tradeType") != null ? Integer.valueOf(params.get("tradeType").toString()) : 1;

        Order order = orderService.createOrder(userId, productId, address, contactPhone, tradeType);
        return Result.success(order);
    }

    /**
     * 获取买家订单列表
     */
    @GetMapping("/buyer")
    public Result<Page<Order>> getBuyerOrders(
            @RequestAttribute Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Order> orders = orderService.getBuyerOrders(userId, status, PageRequest.of(page, size));
        return Result.success(orders);
    }

    /**
     * 获取卖家订单列表
     */
    @GetMapping("/seller")
    public Result<Page<Order>> getSellerOrders(
            @RequestAttribute Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Order> orders = orderService.getSellerOrders(userId, status, PageRequest.of(page, size));
        return Result.success(orders);
    }

    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    public Result<String> cancelOrder(@PathVariable Long orderId, @RequestAttribute Long userId) {
        orderService.cancelOrder(orderId, userId);
        return Result.success("订单已取消");
    }

    /**
     * 确认收货
     */
    @PostMapping("/{orderId}/receive")
    public Result<String> receiveOrder(@PathVariable Long orderId, @RequestAttribute Long userId) {
        orderService.receiveOrder(orderId, userId);
        return Result.success("确认收货成功");
    }
}