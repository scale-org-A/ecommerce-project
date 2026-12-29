package com.ecommerce.backend.infrastructure.repository;

import com.ecommerce.backend.domain.entity.Order;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o JOIN FETCH o.user JOIN FETCH o.store WHERE o.user.id = :userId")
    List<Order> findByUserId(@Param("userId") Long userId);

   
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.store.id = :storeId")
    List<Order> findByStoreId(@Param("storeId") Long storeId);

    @Query("SELECT o FROM Order o JOIN FETCH o.user JOIN FETCH o.store WHERE o.status = :status")
    List<Order> findByStatus(@Param("status") OrderStatus status);

    @Query("SELECT o FROM Order o JOIN FETCH o.user JOIN FETCH o.store WHERE o.id = :id")
    Optional<Order> findById(@Param("id") Long id);

    @Query(
            "SELECT DISTINCT o FROM Order o JOIN FETCH o.user JOIN FETCH o.store "
                    + "LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItemsAndProducts(@Param("id") Long id);

    Optional<Order> findFirstByUser_IdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status);

    @Query("SELECT DISTINCT o.user FROM Order o WHERE o.store.id = :storeId")
    List<User> findCustomersByStoreId(@Param("storeId") Long storeId);

    @Query(value = """
            SELECT COUNT(o.id) as totalOrders,
                   COALESCE(SUM(o.grand_total), 0) as totalSpent,
                   MAX(o.created_at) as lastOrderDate
            FROM orders o
            WHERE o.user_id = :userId
            AND o.store_id = :storeId
            """, nativeQuery = true)
    List<Object[]> getCustomerStatsForStore(@Param("userId") Long userId, @Param("storeId") Long storeId);

    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi WHERE oi.order.user.id = :userId AND oi.product.id = :productId AND oi.order.status = 'DELIVERED'")
    boolean existsByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Query(value = """
            SELECT
                COUNT(o.id) AS totalOrders,
                COALESCE(SUM(o.grand_total), 0) AS totalSpent,
                COUNT(DISTINCT DATE_FORMAT(o.created_at, '%Y-%m')) AS activeMonths
            FROM orders o
            WHERE o.user_id = :userId
            AND (:startDate IS NULL OR o.created_at >= :startDate)
            AND (:endDate IS NULL OR o.created_at <= :endDate)
            """, nativeQuery = true)
    List<Object[]> getUserAnalytics(
            @Param("userId") Long userId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    @Query(value = """
            SELECT
                COUNT(o.id) AS totalOrders,
                COALESCE(SUM(o.grand_total), 0) AS totalRevenue,
                COUNT(DISTINCT o.user_id) AS uniqueCustomers,
                AVG(o.grand_total) AS avgOrderValue
            FROM orders o
            WHERE o.store_id = :storeId
            AND (:startDate IS NULL OR o.created_at >= :startDate)
            AND (:endDate IS NULL OR o.created_at <= :endDate)
            """, nativeQuery = true)
    List<Object[]> getStoreAnalytics(
            @Param("storeId") Long storeId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    @Query(value = """
            SELECT
                COUNT(DISTINCT o.id) AS totalOrders,
                COALESCE(SUM(o.grand_total), 0) AS totalRevenue,
                COUNT(DISTINCT o.user_id) AS totalCustomers,
                COUNT(DISTINCT o.store_id) AS activeStores
            FROM orders o
            WHERE (:startDate IS NULL OR o.created_at >= :startDate)
            AND (:endDate IS NULL OR o.created_at <= :endDate)
            """, nativeQuery = true)
    List<Object[]> getAdminAnalytics(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    @Query(value = """
            SELECT p.id, p.name, p.unit_price, p.sku, s.name AS store_name,
                   COUNT(oi.id) AS order_count
            FROM products p
            JOIN order_items oi ON oi.product_id = p.id
            JOIN orders o ON o.id = oi.order_id
            JOIN stores s ON s.id = p.store_id
            WHERE p.category_id IN (
                SELECT DISTINCT p2.category_id
                FROM orders o2
                JOIN order_items oi2 ON oi2.order_id = o2.id
                JOIN products p2 ON p2.id = oi2.product_id
                WHERE o2.user_id = :userId AND p2.category_id IS NOT NULL
                UNION
                SELECT DISTINCT p4.category_id
                FROM carts c
                JOIN cart_items ci ON ci.cart_id = c.id
                JOIN products p4 ON p4.id = ci.product_id
                WHERE c.user_id = :userId AND p4.category_id IS NOT NULL
            )
            AND p.id NOT IN (
                SELECT DISTINCT p3.id
                FROM orders o3
                JOIN order_items oi3 ON oi3.order_id = o3.id
                JOIN products p3 ON p3.id = oi3.product_id
                WHERE o3.user_id = :userId
                UNION
                SELECT ci2.product_id
                FROM carts c2
                JOIN cart_items ci2 ON ci2.cart_id = c2.id
                WHERE c2.user_id = :userId
            )
            AND p.is_active = true AND p.is_deleted = false
            GROUP BY p.id, p.name, p.unit_price, p.sku, s.name
            ORDER BY order_count DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> getRecommendations(@Param("userId") Long userId);

    @Query(value = """
            SELECT DATE_FORMAT(o.created_at, '%Y-%m') as month,
                   SUM(o.grand_total) as totalSpent
            FROM orders o
            WHERE o.user_id = :userId
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY month ASC
            """, nativeQuery = true)
    List<Object[]> getMonthlySpendingByUser(@Param("userId") Long userId);

    @Query(value = """
            SELECT DATE_FORMAT(o.created_at, '%Y-%m') as month,
                   SUM(o.grand_total) as totalSpent
            FROM orders o
            WHERE o.user_id = :userId
              AND o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY month ASC
            """, nativeQuery = true)
    List<Object[]> getMonthlySpendingByUserFiltered(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT c.name as categoryName,
                   SUM(o.grand_total) as totalSpent
            FROM orders o
            JOIN order_items oi ON oi.order_id = o.id
            JOIN products p ON p.id = oi.product_id
            JOIN categories c ON c.id = p.category_id
            WHERE o.user_id = :userId
            GROUP BY c.name
            ORDER BY totalSpent DESC
            """, nativeQuery = true)
    List<Object[]> getCategorySpendingByUser(@Param("userId") Long userId);

    @Query(value = """
            SELECT c.name AS categoryName,
                   SUM(oi.quantity * oi.unit_price_snapshot) as totalSpent
            FROM orders o
            JOIN order_items oi ON oi.order_id = o.id
            JOIN products p ON p.id = oi.product_id
            JOIN categories c ON c.id = p.category_id
            WHERE o.user_id = :userId
              AND o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY c.name
            ORDER BY totalSpent DESC
            """, nativeQuery = true)
    List<Object[]> getCategorySpendingByUserFiltered(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT AVG(o.grand_total) as avgOrderValue
            FROM orders o
            WHERE o.user_id = :userId
            """, nativeQuery = true)
    List<Object[]> getAvgOrderValueByUser(@Param("userId") Long userId);

    @Query(value = """
            SELECT DATE_FORMAT(o.created_at, '%Y-%m') as month,
                   SUM(o.grand_total) as totalRevenue,
                   COUNT(o.id) as orderCount
            FROM orders o
            WHERE o.store_id = :storeId
            AND (:startDate IS NULL OR o.created_at >= :startDate)
            AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY month ASC
            """, nativeQuery = true)
    List<Object[]> getMonthlyRevenueByStore(
            @Param("storeId") Long storeId,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    @Query(value = """
            SELECT p.name, p.sku, SUM(oi.quantity) AS totalSold, SUM(oi.quantity * oi.unit_price_snapshot) AS revenue
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            JOIN products p ON oi.product_id = p.id
            WHERE o.store_id = :storeId
              AND o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY p.id, p.name, p.sku
            ORDER BY totalSold DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> getTopProductsByStoreFiltered(
            @Param("storeId") Long storeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT c.name AS categoryName,
                   SUM(oi.quantity * oi.unit_price_snapshot) AS revenue
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            JOIN products p ON oi.product_id = p.id
            JOIN categories c ON c.id = p.category_id
            WHERE o.store_id = :storeId
              AND o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY c.name
            ORDER BY revenue DESC
            """, nativeQuery = true)
    List<Object[]> getCategoryRevenueByStoreFiltered(
            @Param("storeId") Long storeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT o.status, COUNT(o.id) as count
            FROM orders o
            WHERE o.store_id = :storeId
            GROUP BY o.status
            """, nativeQuery = true)
    List<Object[]> getOrderStatusBreakdownByStore(@Param("storeId") Long storeId);

    @Query(value = """
            SELECT AVG(r.star_rating) as avgRating,
                   COUNT(r.id) as reviewCount
            FROM reviews r
            JOIN products p ON p.id = r.product_id
            WHERE p.store_id = :storeId
            AND r.is_approved = true
            """, nativeQuery = true)
    List<Object[]> getStoreRatingStats(@Param("storeId") Long storeId);

    @Query(value = """
            SELECT r.star_rating, COUNT(r.id) as count
            FROM reviews r
            JOIN products p ON p.id = r.product_id
            WHERE p.store_id = :storeId
            AND r.is_approved = true
            GROUP BY r.star_rating
            ORDER BY r.star_rating DESC
            """, nativeQuery = true)
    List<Object[]> getStoreRatingDistribution(@Param("storeId") Long storeId);

    @Query(value = """
            SELECT cp.membership_type, COUNT(DISTINCT o.user_id) as customerCount,
                   SUM(o.grand_total) as totalRevenue
            FROM orders o
            JOIN customer_profiles cp ON cp.user_id = o.user_id
            WHERE o.store_id = :storeId
            GROUP BY cp.membership_type
            """, nativeQuery = true)
    List<Object[]> getCustomerSegmentationByStore(@Param("storeId") Long storeId);

    @Query(value = """
            SELECT DATE_FORMAT(o.created_at, '%Y-%m') as month,
                   SUM(o.grand_total) as totalRevenue
            FROM orders o
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY month ASC
            """, nativeQuery = true)
    List<Object[]> getMonthlyRevenuePlatform();

    @Query(value = """
            SELECT s.name as storeName,
                   SUM(o.grand_total) as totalRevenue,
                   COUNT(o.id) as orderCount
            FROM orders o
            JOIN stores s ON s.id = o.store_id
            GROUP BY s.id, s.name
            ORDER BY totalRevenue DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> getTopStoresByRevenue();

    @Query(value = """
            SELECT c.name as categoryName,
                   SUM(oi.quantity * oi.unit_price_snapshot) as revenue
            FROM order_items oi
            JOIN products p ON p.id = oi.product_id
            JOIN categories c ON c.id = p.category_id
            GROUP BY c.name
            ORDER BY revenue DESC
            """, nativeQuery = true)
    List<Object[]> getTopCategoriesPlatform();

    @Query(value = """
            SELECT o.status, COUNT(o.id) as count
            FROM orders o
            GROUP BY o.status
            """, nativeQuery = true)
    List<Object[]> getOrderStatusBreakdownPlatform();

    @Query(value = """
            SELECT DATE_FORMAT(o.created_at, '%Y-%m') as month,
                   SUM(o.grand_total) as totalRevenue
            FROM orders o
            WHERE o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY month ASC
            """, nativeQuery = true)
    List<Object[]> getMonthlyRevenuePlatformFiltered(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT s.name as storeName,
                   SUM(o.grand_total) as totalRevenue,
                   COUNT(o.id) as orderCount
            FROM orders o
            JOIN stores s ON s.id = o.store_id
            WHERE o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY s.id, s.name
            ORDER BY totalRevenue DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> getTopStoresByRevenueFiltered(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT c.name as categoryName,
                   SUM(oi.quantity * oi.unit_price_snapshot) as revenue
            FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            JOIN products p ON p.id = oi.product_id
            JOIN categories c ON c.id = p.category_id
            WHERE o.status != 'CANCELLED'
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY c.name
            ORDER BY revenue DESC
            """, nativeQuery = true)
    List<Object[]> getTopCategoriesPlatformFiltered(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT o.status, COUNT(o.id) as count
            FROM orders o
            WHERE (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY o.status
            """, nativeQuery = true)
    List<Object[]> getOrderStatusBreakdownPlatformFiltered(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT s.name as storeName,
                   AVG(r.star_rating) as avgRating,
                   COUNT(r.id) as reviewCount
            FROM stores s
            LEFT JOIN products p ON p.store_id = s.id
            LEFT JOIN reviews r ON r.product_id = p.id
            GROUP BY s.id, s.name
            ORDER BY avgRating DESC
            """, nativeQuery = true)
    List<Object[]> getCrossStoreComparison();

    @Query(value = """
            SELECT sh.mode_of_shipment,
                   COUNT(sh.id) as shipmentCount,
                   SUM(CASE WHEN sh.status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered
            FROM shipments sh
            GROUP BY sh.mode_of_shipment
            """, nativeQuery = true)
    List<Object[]> getShipmentPerformance();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Shipment s WHERE s.order.user.id = :userId")
    void deleteShipmentsByOrderUserId(@Param("userId") Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Return r WHERE r.user.id = :userId OR r.order.user.id = :userId")
    void deleteReturnsByUserOrOrderUserId(@Param("userId") Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM OrderItem oi WHERE oi.order.user.id = :userId")
    void deleteOrderItemsByOrderUserId(@Param("userId") Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Order o WHERE o.user.id = :userId")
    void deleteOrdersByUserId(@Param("userId") Long userId);

    default void deleteByUserId(Long userId) {
        deleteShipmentsByOrderUserId(userId);
        deleteReturnsByUserOrOrderUserId(userId);
        deleteOrderItemsByOrderUserId(userId);
        deleteOrdersByUserId(userId);
    }
}
