package nhom5.lemanhcuong.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Order;
import nhom5.lemanhcuong.service.OrderService;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {
    private final OrderService orderService;
    
    /**
     * Show all orders for admin
     */
    @GetMapping
    public String showAllOrders(@RequestParam(required = false) String status, Model model) {
        List<Order> orders;
        
        if (status != null && !status.isEmpty()) {
            try {
                Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                orders = orderService.getOrdersByStatus(orderStatus);
            } catch (IllegalArgumentException e) {
                orders = orderService.getAllOrders();
            }
        } else {
            orders = orderService.getAllOrders();
        }
        
        // Calculate statistics
        long totalOrders = orders.size();
        long pendingOrders = orders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.PENDING)
                .count();
        long processingOrders = orders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.PROCESSING)
                .count();
        double totalRevenue = orders.stream()
                .filter(o -> o.getStatus() != Order.OrderStatus.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
        
        model.addAttribute("orders", orders);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("processingOrders", processingOrders);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("currentStatus", status);
        model.addAttribute("statuses", Order.OrderStatus.values());
        
        return "admin/orders";
    }
    
    /**
     * Show order detail
     */
    @GetMapping("/{id}")
    public String showOrderDetail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return orderService.getOrderById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    model.addAttribute("statuses", Order.OrderStatus.values());
                    return "admin/order-detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Order not found");
                    return "redirect:/admin/orders";
                });
    }
    
    /**
     * Update order status
     */
    @PostMapping("/{id}/update-status")
    public String updateOrderStatus(@PathVariable Long id, 
                                      @RequestParam String status,
                                      RedirectAttributes redirectAttributes) {
        try {
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            orderService.updateOrderStatus(id, newStatus);
            redirectAttributes.addFlashAttribute("success", "Order status updated successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Invalid order status");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating order status: " + e.getMessage());
        }
        
        return "redirect:/admin/orders/" + id;
    }
    
    /**
     * Cancel order
     */
    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("success", "Order cancelled successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error cancelling order: " + e.getMessage());
        }
        
        return "redirect:/admin/orders/" + id;
    }
    
    /**
     * Get all orders as JSON (for modal)
     */
    @GetMapping("/list")
    @ResponseBody
    public List<Order> getAllOrdersJson() {
        return orderService.getAllOrders();
    }
    
    /**
     * Get order detail as JSON (for modal)
     */
    @GetMapping("/{id}/json")
    @ResponseBody
    public Order getOrderDetailJson(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
    
    /**
     * Update order status via AJAX
     */
    @PostMapping("/{id}/update-status-ajax")
    @ResponseBody
    public Map<String, Object> updateOrderStatusAjax(@PathVariable Long id, 
                                                      @RequestParam String status) {
        try {
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            orderService.updateOrderStatus(id, newStatus);
            return Map.of("success", true, "message", "Order status updated successfully");
        } catch (IllegalArgumentException e) {
            return Map.of("success", false, "message", "Invalid order status");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }
    
    /**
     * Cancel order via AJAX
     */
    @PostMapping("/{id}/cancel-ajax")
    @ResponseBody
    public Map<String, Object> cancelOrderAjax(@PathVariable Long id) {
        try {
            orderService.cancelOrder(id);
            return Map.of("success", true, "message", "Order cancelled successfully");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }
    
    /**
     * Get order statistics (for dashboard)
     */
    @GetMapping("/statistics")
    @ResponseBody
    public Map<String, Object> getOrderStatistics() {
        List<Order> allOrders = orderService.getAllOrders();
        
        Map<Order.OrderStatus, Long> ordersByStatus = allOrders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        
        double totalRevenue = allOrders.stream()
                .filter(o -> o.getStatus() != Order.OrderStatus.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
        
        return Map.of(
                "totalOrders", allOrders.size(),
                "ordersByStatus", ordersByStatus,
                "totalRevenue", totalRevenue
        );
    }
}
