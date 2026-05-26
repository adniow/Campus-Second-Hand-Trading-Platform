package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.ReportDTO;
import org.example.campussecondhandplatform.entity.Report;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    /**
     * 创建举报
     */
    @Transactional
    public Report createReport(ReportDTO reportDTO, Long reporterId) {
        Report report = new Report();
        report.setUserId(reporterId);
        report.setTargetType(reportDTO.getTargetType());
        report.setTargetId(reportDTO.getTargetId());
        report.setReason(reportDTO.getReason());
        report.setDescription(reportDTO.getDescription());
        report.setImages(reportDTO.getEvidenceImages() != null ? reportDTO.getEvidenceImages().toString() : "[]");
        report.setStatus(0); // 待处理

        Report savedReport = reportRepository.save(report);

        log.info("用户{}举报了{}ID为{}的内容", reporterId,
                reportDTO.getTargetType() == 1 ? "商品" : "用户", reportDTO.getTargetId());
        return savedReport;
    }

    /**
     * 获取待处理举报列表
     */
    public Page<Report> getPendingReports(Pageable pageable) {
        return reportRepository.findByStatusOrderByCreatedAtAsc(0, pageable);
    }

    /**
     * 获取用户举报历史
     */
    public Page<Report> getUserReports(Long userId, Pageable pageable) {
        return reportRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 处理举报
     */
    @Transactional
    public void handleReport(Long reportId, Long handlerId, Integer result, String handleResult) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException("举报不存在"));

        report.setStatus(result); // 1-已处理，2-已驳回
        report.setHandlerId(handlerId);
        report.setHandleResult(handleResult);

        reportRepository.save(report);

        log.info("管理员{}处理了举报{}，结果：{}", handlerId, reportId, result == 1 ? "通过" : "驳回");
    }

    /**
     * 获取举报详情
     */
    public Report getReportDetail(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException("举报不存在"));
    }

    /**
     * 获取所有举报（管理员用）
     */
    public Page<Report> getAllReports(Integer status, Pageable pageable) {
        if (status != null) {
            return reportRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            return reportRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
    }
}