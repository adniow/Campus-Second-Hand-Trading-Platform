package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.dto.AdminLoginDTO;
import org.example.campussecondhandplatform.entity.Product;
import org.example.campussecondhandplatform.entity.Report;
import org.example.campussecondhandplatform.entity.User;
import org.example.campussecondhandplatform.service.AdminService;
import org.example.campussecondhandplatform.service.ProductService;
import org.example.campussecondhandplatform.service.ReportService;
import org.example.campussecondhandplatform.service.OrderService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final ReportService reportService;
    private final OrderService orderService;

    /**
     * Admin login
     */
    @PostMapping("/login")
    public Result<?> adminLogin(@Valid @RequestBody AdminLoginDTO loginDTO) {
        Map<String, Object> result = adminService.adminLogin(loginDTO);
        return Result.success(result);
    }

    /**
     * Get pending verification users
     */
    @GetMapping("/users/verification")
    public Result<?> getPendingVerificationUsers(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.getPendingVerificationUsers(pageable);
        return Result.success(users);
    }

    /**
     * Verify user identity
     */
    @PostMapping("/users/{userId}/verify")
    public Result<?> verifyUser(@PathVariable Long userId,
                               @RequestParam Integer result,
                               @RequestParam(required = false) String reason) {
        adminService.verifyUser(userId, result, reason);
        return Result.success("Verification completed");
    }

    /**
     * Ban user
     */
    @PostMapping("/users/{userId}/ban")
    public Result<?> banUser(@PathVariable Long userId,
                            @RequestParam(required = false) Integer days,
                            @RequestParam String reason) {
        adminService.banUser(userId, days, reason);
        return Result.success("User banned successfully");
    }

    /**
     * Unban user
     */
    @PostMapping("/users/{userId}/unban")
    public Result<?> unbanUser(@PathVariable Long userId) {
        adminService.unbanUser(userId);
        return Result.success("User unbanned successfully");
    }

    /**
     * Get all users
     */
    @GetMapping("/users")
    public Result<?> getAllUsers(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Integer status,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.getAllUsers(keyword, status, pageable);
        return Result.success(users);
    }

    /**
     * Get pending products
     */
    @GetMapping("/products/pending")
    public Result<?> getPendingProducts(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getPendingProducts(pageable);
        return Result.success(products);
    }

    /**
     * Audit product
     */
    @PostMapping("/products/{productId}/audit")
    public Result<?> auditProduct(@PathVariable Long productId,
                                 @RequestParam Integer status,
                                 @RequestParam(required = false) String reason) {
        productService.auditProduct(productId, status, reason);
        return Result.success("Product audit completed");
    }

    /**
     * Get pending reports
     */
    @GetMapping("/reports/pending")
    public Result<?> getPendingReports(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Report> reports = reportService.getPendingReports(pageable);
        return Result.success(reports);
    }

    /**
     * Handle report
     */
    @PostMapping("/reports/{reportId}/handle")
    public Result<?> handleReport(@PathVariable Long reportId,
                                 @RequestParam Integer result,
                                 @RequestParam String handleResult,
                                 @RequestAttribute Long userId) {
        reportService.handleReport(reportId, userId, result, handleResult);
        return Result.success("Report handled successfully");
    }

    /**
     * Get all reports
     */
    @GetMapping("/reports")
    public Result<?> getAllReports(@RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Report> reports = reportService.getAllReports(status, pageable);
        return Result.success(reports);
    }

    /**
     * Get all orders
     */
    @GetMapping("/orders")
    public Result<?> getAllOrders(@RequestParam(required = false) Integer status,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<org.example.campussecondhandplatform.entity.Order> orders = orderService.getAllOrders(status, pageable);
        return Result.success(orders);
    }

    /**
     * Get system statistics
     */
    @GetMapping("/stats")
    public Result<?> getSystemStats() {
        Map<String, Object> stats = adminService.getSystemStatistics();
        return Result.success(stats);
    }

    /**
     * Clear all cache
     */
    @PostMapping("/cache/clear")
    public Result<?> clearCache() {
        adminService.clearAllCache();
        return Result.success("Cache cleared successfully");
    }

    /**
     * Get admin info
     */
    @GetMapping("/info")
    public Result<?> getAdminInfo(@RequestAttribute Long userId) {
        return Result.success(adminService.getAdminInfo(userId));
    }
}