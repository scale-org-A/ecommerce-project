package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // ==================== INDIVIDUAL ====================

    @Operation(summary = "Kullanıcı genel analitikleri")
    @GetMapping("/my")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<Map<String, Object>> getMyAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<Object[]> rows = orderRepository.getUserAnalytics(user.getId(), startDate, endDate);
        return ResponseEntity.ok(rows.isEmpty() ? Map.of() : toUserAnalyticsMap(rows.get(0)));
    }

    @Operation(summary = "Aylık harcama trendi")
    @GetMapping("/my/monthly")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<Map<String, Object>>> getMyMonthlySpending(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getMonthlySpendingByUserFiltered(user.getId(), start, end)
                .stream().map(r -> Map.of("month", r[0], "totalSpent", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Kategori bazlı harcama")
    @GetMapping("/my/categories")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<Map<String, Object>>> getMyCategorySpending(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getCategorySpendingByUserFiltered(user.getId(), start, end)
                .stream().map(r -> Map.of("categoryName", r[0], "totalSpent", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Ürün önerileri")
    @GetMapping("/recommendations")
    @PreAuthorize("hasRole('INDIVIDUAL')")
    public ResponseEntity<List<Map<String, Object>>> getRecommendations(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getRecommendations(user.getId()).stream()
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", r[0]); m.put("name", r[1]);
                    m.put("unit_price", r[2]); m.put("sku", r[3]);
                    m.put("store_name", r[4]); m.put("order_count", r[5]);
                    return m;
                }).collect(Collectors.toList()));
    }

    // ==================== CORPORATE ====================

    @Operation(summary = "Mağaza genel analitikleri")
    @GetMapping("/store")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<Map<String, Object>> getStoreAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<Object[]> rows = orderRepository.getStoreAnalytics(user.getStore().getId(), startDate, endDate);
        return ResponseEntity.ok(rows.isEmpty() ? Map.of() : toStoreAnalyticsMap(rows.get(0)));
    }

    @Operation(summary = "Aylık gelir trendi")
    @GetMapping("/store/monthly")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getStoreMonthlyRevenue(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getMonthlyRevenueByStore(user.getStore().getId(), startDate, endDate)
                .stream().map(r -> Map.of("month", r[0], "totalRevenue", r[1], "orderCount", r[2]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "En çok satan ürünler")
    @GetMapping("/store/top-products")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getTopProducts(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getTopProductsByStoreFiltered(
                        user.getStore().getId(),
                        parseAnalyticsStart(startDate),
                        parseAnalyticsEnd(endDate))
                .stream().map(r -> Map.of("name", r[0], "sku", r[1], "totalSold", r[2], "revenue", r[3]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Kategori satış dağılımı")
    @GetMapping("/store/categories")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getStoreCategoryRevenue(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getCategoryRevenueByStoreFiltered(
                        user.getStore().getId(),
                        parseAnalyticsStart(startDate),
                        parseAnalyticsEnd(endDate))
                .stream().map(r -> Map.of("categoryName", r[0], "revenue", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Sipariş durum dağılımı")
    @GetMapping("/store/order-status")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getStoreOrderStatus(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getOrderStatusBreakdownByStore(user.getStore().getId())
                .stream().map(r -> Map.of("status", r[0], "count", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Mağaza rating istatistikleri")
    @GetMapping("/store/rating-stats")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<Map<String, Object>> getStoreRatingStats(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<Object[]> rows = orderRepository.getStoreRatingStats(user.getStore().getId());
        if (rows.isEmpty()) return ResponseEntity.ok(Map.of());
        Object[] r = rows.get(0);
        return ResponseEntity.ok(Map.of("avgRating", r[0], "reviewCount", r[1]));
    }

    @Operation(summary = "Mağaza rating dağılımı")
    @GetMapping("/store/rating-distribution")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getStoreRatingDistribution(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getStoreRatingDistribution(user.getStore().getId())
                .stream().map(r -> Map.of("starRating", r[0], "count", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Müşteri segmentasyonu")
    @GetMapping("/store/customer-segments")
    @PreAuthorize("hasRole('CORPORATE')")
    public ResponseEntity<List<Map<String, Object>>> getCustomerSegmentation(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(orderRepository.getCustomerSegmentationByStore(user.getStore().getId())
                .stream().map(r -> Map.of("membershipType", r[0], "customerCount", r[1], "totalRevenue", r[2]))
                .collect(Collectors.toList()));
    }

    // ==================== ADMIN ====================

    @Operation(summary = "Platform genel analitikleri")
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAdminAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<Object[]> rows = orderRepository.getAdminAnalytics(startDate, endDate);
        return ResponseEntity.ok(rows.isEmpty() ? Map.of() : toAdminAnalyticsMap(rows.get(0)));
    }

    @Operation(summary = "Platform aylık gelir trendi")
    @GetMapping("/admin/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getPlatformMonthlyRevenue(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getMonthlyRevenuePlatformFiltered(start, end)
                .stream().map(r -> Map.of("month", r[0], "totalRevenue", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "En iyi mağazalar")
    @GetMapping("/admin/top-stores")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getTopStores(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getTopStoresByRevenueFiltered(start, end)
                .stream().map(r -> Map.of("storeName", r[0], "totalRevenue", r[1], "orderCount", r[2]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "En iyi kategoriler")
    @GetMapping("/admin/top-categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getTopCategories(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getTopCategoriesPlatformFiltered(start, end)
                .stream().map(r -> Map.of("categoryName", r[0], "revenue", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Platform sipariş durum dağılımı")
    @GetMapping("/admin/order-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getPlatformOrderStatus(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDateTime start = parseAnalyticsStart(startDate);
        LocalDateTime end = parseAnalyticsEnd(endDate);
        return ResponseEntity.ok(orderRepository.getOrderStatusBreakdownPlatformFiltered(start, end)
                .stream().map(r -> Map.of("status", r[0], "count", r[1]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Cross-store karşılaştırma")
    @GetMapping("/admin/cross-store")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getCrossStoreComparison() {
        return ResponseEntity.ok(orderRepository.getCrossStoreComparison()
                .stream().map(r -> Map.of("storeName", r[0], "avgRating", r[1], "reviewCount", r[2]))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "Kargo performansı")
    @GetMapping("/admin/shipment-performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getShipmentPerformance() {
        return ResponseEntity.ok(orderRepository.getShipmentPerformance()
                .stream().map(r -> Map.of("mode", r[0], "shipmentCount", r[1], "delivered", r[2]))
                .collect(Collectors.toList()));
    }

    // ==================== HELPERS ====================

    private static LocalDateTime parseAnalyticsStart(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return LocalDate.parse(date).atStartOfDay();
    }

    private static LocalDateTime parseAnalyticsEnd(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return LocalDate.parse(date).atTime(LocalTime.MAX);
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    private static Map<String, Object> toUserAnalyticsMap(Object[] row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrders", row[0]);
        m.put("totalSpent", row[1]);
        m.put("activeMonths", row[2]);
        return m;
    }

    private static Map<String, Object> toStoreAnalyticsMap(Object[] row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrders", row[0]);
        m.put("totalRevenue", row[1]);
        m.put("uniqueCustomers", row[2]);
        m.put("avgOrderValue", row[3]);
        return m;
    }

    private static Map<String, Object> toAdminAnalyticsMap(Object[] row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrders", row[0]);
        m.put("totalRevenue", row[1]);
        m.put("totalCustomers", row[2]);
        m.put("activeStores", row[3]);
        return m;
    }
}
