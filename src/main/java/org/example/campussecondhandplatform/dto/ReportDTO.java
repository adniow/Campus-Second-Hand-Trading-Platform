package org.example.campussecondhandplatform.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class ReportDTO {

    @NotNull(message = "举报对象类型不能为空")
    private Integer targetType; // 1-商品，2-用户

    @NotNull(message = "举报对象ID不能为空")
    private Long targetId;

    @NotBlank(message = "举报原因不能为空")
    private String reason;

    private String description;

    private String[] evidenceImages;
}