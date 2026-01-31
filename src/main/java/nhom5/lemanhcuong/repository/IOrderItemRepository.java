package nhom5.lemanhcuong.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import nhom5.lemanhcuong.model.OrderItem;

@Repository
public interface IOrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
    
    // Đếm số lượng order items chứa book này
    long countByBookId(Long bookId);
}
