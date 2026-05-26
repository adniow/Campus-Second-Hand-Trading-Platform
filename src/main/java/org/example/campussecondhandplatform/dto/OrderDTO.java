package org.example.campussecondhandplatform.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

@Data
public class OrderDTO {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    private String buyerMessage;

    private String address;

    private String contactPhone;

    private Integer tradeType = 1; // 1-自提，2-邮寄
}