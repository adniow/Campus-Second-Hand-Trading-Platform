package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "`order`")
public class Order extends BaseEntity {

    @Column(name = "order_no", unique = true, nullable = false, length = 32)
    private String orderNo;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private Integer status = 0;  // 0-待付款,1-待发货,2-待收货,3-已完成,4-已取消

    @Column(name = "buyer_message", length = 500)
    private String buyerMessage;

    @Column(length = 500)
    private String address;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "trade_type")
    private Integer tradeType = 1;

    @Column(name = "pay_time")
    private LocalDateTime payTime;

    @Column(name = "deliver_time")
    private LocalDateTime deliverTime;

    @Column(name = "receive_time")
    private LocalDateTime receiveTime;

    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;
}