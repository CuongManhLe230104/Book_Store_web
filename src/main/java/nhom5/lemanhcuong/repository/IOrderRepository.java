package nhom5.lemanhcuong.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import nhom5.lemanhcuong.model.Order;

@Repository
public interface IOrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Order> findByUserUsernameOrderByCreatedAtDesc(String username);
    
    Optional<Order> findByOrderNumber(String orderNumber);
    
    List<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status);
    
    // Đếm số lượng đơn hàng của user
    long countByUserId(Long userId);
}
