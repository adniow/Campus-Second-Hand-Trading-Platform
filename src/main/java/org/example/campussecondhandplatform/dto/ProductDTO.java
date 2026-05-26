package org.example.campussecondhandplatform.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {
    private Long id;

    @NotBlank(message = "商品名称不能为空")
    @Size(min = 2, max = 100, message = "商品名称长度2-100字符")
    private String name;

    @Size(max = 1000, message = "商品描述不超过1000字符")
    private String description;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格最小0.01元")
    @DecimalMax(value = "99999.99", message = "价格最大99999.99元")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "请选择商品分类")
    private Integer categoryId;

    @Min(value = 1, message = "成色选择有误")
    @Max(value = 4, message = "成色选择有误")
    private Integer condition;

    @Min(value = 1, message = "交易方式选择有误")
    @Max(value = 3, message = "交易方式选择有误")
    private Integer tradeType;

    private List<String> images;
}