package nhom5.lemanhcuong.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.exception.InvalidOperationException;
import nhom5.lemanhcuong.exception.ResourceNotFoundException;
import nhom5.lemanhcuong.model.Cart;
import nhom5.lemanhcuong.model.CartItem;
import nhom5.lemanhcuong.model.Order;
import nhom5.lemanhcuong.model.OrderItem;
import nhom5.lemanhcuong.repository.IOrderItemRepository;
import nhom5.lemanhcuong.repository.IOrderRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final IOrderRepository orderRepository;
    private final IOrderItemRepository orderItemRepository;
    private final CartService cartService;
    
    /**
     * Create order from current user's cart
     */
    public Order createOrderFromCart(String customerName, String email, String phone, 
                                      String shippingAddress, String city, String postalCode, String notes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // Get user's cart
        Cart cart = cartService.getOrCreateCart(username);
        
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Create order
        Order order = Order.builder()
                .user(cart.getUser())
                .orderNumber(generateOrderNumber())
                .totalAmount(cart.getTotalPrice())
                .status(Order.OrderStatus.PENDING)
                .customerName(customerName)
                .email(email)
                .phone(phone)
                .shippingAddress(shippingAddress)
                .city(city)
                .postalCode(postalCode)
                .notes(notes)
                .build();
        
        // Copy cart items to order items
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(cartItem.getBook())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getPrice())
                    .build();
            order.addItem(orderItem);
        }
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Clear cart after successful order
        cartService.clearCart(username);
        
        return savedOrder;
    }
    
    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int)(Math.random() * 10000));
        return "ORD" + timestamp + random;
    }
    
    /**
     * Get order by ID
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    /**
     * Get order by order number
     */
    public Optional<Order> getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    /**
     * Get all orders for current user
     */
    public List<Order> getUserOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return orderRepository.findByUserUsernameOrderByCreatedAtDesc(username);
    }
    
    /**
     * Get all orders for a specific user (for admin)
     */
    public List<Order> getUserOrders(String username) {
        return orderRepository.findByUserUsernameOrderByCreatedAtDesc(username);
    }
    
    /**
     * Get all orders (for admin)
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    /**
     * Update order status
     */
    public Order updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        
        Order.OrderStatus currentStatus = order.getStatus();
        
        // Kiểm tra logic chuyển trạng thái hợp lệ
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new InvalidOperationException(
                "Không thể chuyển trạng thái từ " + currentStatus + " sang " + newStatus + ". " +
                "Vui lòng kiểm tra lại quy trình xử lý đơn hàng."
            );
        }
        
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
    
    /**
     * Kiểm tra chuyển trạng thái hợp lệ
     */
    private boolean isValidStatusTransition(Order.OrderStatus from, Order.OrderStatus to) {
        // Đơn hàng đã hủy hoặc đã giao không thể chuyển sang trạng thái khác
        if (from == Order.OrderStatus.CANCELLED || from == Order.OrderStatus.DELIVERED) {
            return false;
        }
        
        // Logic chuyển trạng thái hợp lệ
        switch (from) {
            case PENDING:
                return to == Order.OrderStatus.CONFIRMED || to == Order.OrderStatus.CANCELLED;
            case CONFIRMED:
                return to == Order.OrderStatus.PROCESSING || to == Order.OrderStatus.CANCELLED;
            case PROCESSING:
                return to == Order.OrderStatus.SHIPPING || to == Order.OrderStatus.CANCELLED;
            case SHIPPING:
                return to == Order.OrderStatus.DELIVERED || to == Order.OrderStatus.CANCELLED;
            default:
                return false;
        }
    }
    
    /**
     * Cancel order (only if status is PENDING or CONFIRMED)
     */
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        
        // Check if order can be cancelled
        if (order.getStatus() == Order.OrderStatus.PENDING || 
            order.getStatus() == Order.OrderStatus.CONFIRMED) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            return orderRepository.save(order);
        } else if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new InvalidOperationException("Đơn hàng này đã được hủy trước đó");
        } else if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new InvalidOperationException("Không thể hủy đơn hàng đã giao thành công");
        } else {
            throw new InvalidOperationException(
                "Không thể hủy đơn hàng ở trạng thái " + order.getStatus() + ". " +
                "Đơn hàng chỉ có thể hủy khi ở trạng thái PENDING hoặc CONFIRMED."
            );
        }
    }
    
    /**
     * Get orders by status (for admin)
     */
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }
}
