package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.dto.EvaluationDTO;
import org.example.campussecondhandplatform.entity.Evaluation;
import org.example.campussecondhandplatform.service.EvaluationService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    /**
     * 创建评价
     */
    @PostMapping
    public Result<?> createEvaluation(@Valid @RequestBody EvaluationDTO evaluationDTO,
                                     @RequestAttribute Long userId) {
        Evaluation evaluation = evaluationService.createEvaluation(evaluationDTO, userId);
        return Result.success(evaluation);
    }

    /**
     * 获取商品评价列表
     */
    @GetMapping("/product/{productId}")
    public Result<?> getProductEvaluations(@PathVariable Long productId,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Evaluation> evaluations = evaluationService.getProductEvaluations(productId, pageable);
        return Result.success(evaluations);
    }

    /**
     * 获取用户收到的评价
     */
    @GetMapping("/received")
    public Result<?> getUserReceivedEvaluations(@RequestAttribute Long userId,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Evaluation> evaluations = evaluationService.getUserReceivedEvaluations(userId, pageable);
        return Result.success(evaluations);
    }

    /**
     * 获取用户发出的评价
     */
    @GetMapping("/sent")
    public Result<?> getUserSentEvaluations(@RequestAttribute Long userId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Evaluation> evaluations = evaluationService.getUserSentEvaluations(userId, pageable);
        return Result.success(evaluations);
    }

    /**
     * 获取商品平均评分
     */
    @GetMapping("/product/{productId}/rating")
    public Result<?> getProductRating(@PathVariable Long productId) {
        Double averageRating = evaluationService.getProductAverageRating(productId);
        return Result.success(Map.of("averageRating", averageRating != null ? averageRating : 0.0));
    }

    /**
     * 获取用户平均评分
     */
    @GetMapping("/user/{userId}/rating")
    public Result<?> getUserRating(@PathVariable Long userId) {
        Double averageRating = evaluationService.getUserAverageRating(userId);
        return Result.success(Map.of("averageRating", averageRating != null ? averageRating : 0.0));
    }

    /**
     * 获取评价统计
     */
    @GetMapping("/stats/{targetId}")
    public Result<?> getEvaluationStats(@PathVariable Long targetId,
                                       @RequestParam(defaultValue = "true") boolean isProduct) {
        Map<String, Object> stats = evaluationService.getEvaluationStatistics(targetId, isProduct);
        return Result.success(stats);
    }

    /**
     * 获取评价详情
     */
    @GetMapping("/{evaluationId}")
    public Result<?> getEvaluationDetail(@PathVariable Long evaluationId) {
        Evaluation evaluation = evaluationService.getEvaluationDetail(evaluationId);
        return Result.success(evaluation);
    }

    /**
     * 检查订单是否已评价
     */
    @GetMapping("/order/{orderId}/check")
    public Result<?> checkOrderEvaluated(@PathVariable Long orderId) {
        boolean isEvaluated = evaluationService.isOrderEvaluated(orderId);
        return Result.success(Map.of("isEvaluated", isEvaluated));
    }

    /**
     * 获取最新评价
     */
    @GetMapping("/latest")
    public Result<?> getLatestEvaluations(@RequestParam(defaultValue = "10") int limit) {
        List<Evaluation> evaluations = evaluationService.getLatestEvaluations(limit);
        return Result.success(evaluations);
    }
}