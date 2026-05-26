package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.EvaluationDTO;
import org.example.campussecondhandplatform.entity.Evaluation;
import org.example.campussecondhandplatform.entity.Order;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.EvaluationRepository;
import org.example.campussecondhandplatform.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final OrderRepository orderRepository;

    /**
     * 创建评价
     */
    @Transactional
    public Evaluation createEvaluation(EvaluationDTO evaluationDTO, Long buyerId) {
        Order order = orderRepository.findById(evaluationDTO.getOrderId())
                .orElseThrow(() -> new BusinessException("订单不存在"));

        // 验证权限
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权对此订单进行评价");
        }

        // 验证订单状态
        if (order.getStatus() != 3) { // 已完成
            throw new BusinessException("只有已完成的订单才能评价");
        }

        // 检查是否已经评价过
        if (evaluationRepository.existsByOrderId(evaluationDTO.getOrderId())) {
            throw new BusinessException("此订单已评价过");
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(evaluationDTO.getOrderId());
        evaluation.setProductId(order.getProductId());
        evaluation.setBuyerId(buyerId);
        evaluation.setSellerId(order.getSellerId());
        evaluation.setRating(evaluationDTO.getRating());
        evaluation.setContent(evaluationDTO.getContent());
        evaluation.setImages(evaluationDTO.getImages() != null ? Arrays.toString(evaluationDTO.getImages()) : null);
        evaluation.setIsAnonymous(evaluationDTO.getIsAnonymous() != null ? evaluationDTO.getIsAnonymous() : false);

        Evaluation savedEvaluation = evaluationRepository.save(evaluation);

        log.info("用户{}对订单{}进行了评价", buyerId, evaluationDTO.getOrderId());
        return savedEvaluation;
    }

    /**
     * 获取商品评价列表
     */
    public Page<Evaluation> getProductEvaluations(Long productId, Pageable pageable) {
        return evaluationRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
    }

    /**
     * 获取用户收到的评价
     */
    public Page<Evaluation> getUserReceivedEvaluations(Long userId, Pageable pageable) {
        return evaluationRepository.findBySellerIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 获取用户发出的评价
     */
    public Page<Evaluation> getUserSentEvaluations(Long userId, Pageable pageable) {
        return evaluationRepository.findByBuyerIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 计算商品平均评分
     */
    public Double getProductAverageRating(Long productId) {
        return evaluationRepository.getAverageRatingByProductId(productId);
    }

    /**
     * 计算用户平均评分
     */
    public Double getUserAverageRating(Long userId) {
        return evaluationRepository.getAverageRatingBySellerId(userId);
    }

    /**
     * 获取评价统计
     */
    public Map<String, Object> getEvaluationStatistics(Long targetId, boolean isProduct) {
        Map<String, Object> stats = new HashMap<>();

        Double avgRating;
        Long totalCount;
        Map<Integer, Long> ratingDistribution = new HashMap<>();

        if (isProduct) {
            avgRating = evaluationRepository.getAverageRatingByProductId(targetId);
            totalCount = evaluationRepository.countByProductId(targetId);
            List<Object[]> distributions = evaluationRepository.getRatingDistributionByProductId(targetId);
            for (Object[] row : distributions) {
                ratingDistribution.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
            }
        } else {
            avgRating = evaluationRepository.getAverageRatingBySellerId(targetId);
            totalCount = evaluationRepository.countBySellerId(targetId);
            List<Object[]> distributions = evaluationRepository.getRatingDistributionBySellerId(targetId);
            for (Object[] row : distributions) {
                ratingDistribution.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
            }
        }

        stats.put("averageRating", avgRating != null ? avgRating : 0.0);
        stats.put("totalCount", totalCount != null ? totalCount : 0L);
        stats.put("ratingDistribution", ratingDistribution);

        return stats;
    }

    /**
     * 获取评价详情
     */
    public Evaluation getEvaluationDetail(Long evaluationId) {
        return evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new BusinessException("评价不存在"));
    }

    /**
     * 检查订单是否已评价
     */
    public boolean isOrderEvaluated(Long orderId) {
        return evaluationRepository.existsByOrderId(orderId);
    }

    /**
     * 获取最新的评价（用于展示）
     */
    public List<Evaluation> getLatestEvaluations(int limit) {
        return evaluationRepository.findTopNByOrderByCreatedAtDesc(Pageable.ofSize(limit));
    }

    /**
     * 管理员获取所有评价
     */
    public Page<Evaluation> getAllEvaluations(Pageable pageable) {
        return evaluationRepository.findAll(pageable);
    }

    /**
     * 删除评价（管理员用）
     */
    @Transactional
    public void deleteEvaluation(Long evaluationId) {
        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new BusinessException("评价不存在"));

        evaluationRepository.delete(evaluation);
        log.info("管理员删除了评价{}", evaluationId);
    }
}