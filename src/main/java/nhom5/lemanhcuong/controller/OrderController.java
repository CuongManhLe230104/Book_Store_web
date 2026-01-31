package nhom5.lemanhcuong.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Order;
import nhom5.lemanhcuong.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    
    /**
     * Create order from cart
     */
    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody CheckoutRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderService.createOrderFromCart(
                    request.getCustomerName(),
                    request.getEmail(),
                    request.getPhone(),
                    request.getShippingAddress(),
                    request.getCity(),
                    request.getPostalCode(),
                    request.getNotes()
            );
            
            response.put("success", true);
            response.put("message", "Order created successfully");
            response.put("orderNumber", order.getOrderNumber());
            response.put("orderId", order.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get user's orders
     */
    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getMyOrders() {
        List<Order> orders = orderService.getUserOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Get order by order number
     */
    @GetMapping("/{orderNumber}")
    public ResponseEntity<Order> getOrderByNumber(@PathVariable String orderNumber) {
        return orderService.getOrderByOrderNumber(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Cancel order
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable Long orderId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderService.cancelOrder(orderId);
            response.put("success", true);
            response.put("message", "Order cancelled successfully");
            response.put("order", order);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // DTO for checkout request
    @lombok.Data
    public static class CheckoutRequest {
        private String customerName;
        private String email;
        private String phone;
        private String shippingAddress;
        private String city;
        private String postalCode;
        private String notes;
    }
}
