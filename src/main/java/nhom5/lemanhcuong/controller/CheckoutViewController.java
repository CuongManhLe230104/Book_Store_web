package nhom5.lemanhcuong.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Cart;
import nhom5.lemanhcuong.model.Order;
import nhom5.lemanhcuong.service.CartService;
import nhom5.lemanhcuong.service.OrderService;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class CheckoutViewController {
    private final CartService cartService;
    private final OrderService orderService;
    
    /**
     * Show checkout page
     */
    @GetMapping("/checkout")
    public String showCheckout(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        String username = authentication.getName();
        Cart cart = cartService.getOrCreateCart(username);
        
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }
        
        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", cart.getTotalPrice());
        model.addAttribute("tax", cart.getTotalPrice() * 0.1); // 10% tax
        model.addAttribute("total", cart.getTotalPrice() * 1.1);
        
        return "checkout/checkout";
    }
    
    /**
     * Show order success page
     */
    @GetMapping("/order-success")
    public String showOrderSuccess(@RequestParam String orderNumber, Model model) {
        Order order = orderService.getOrderByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        model.addAttribute("order", order);
        return "checkout/order-success";
    }
    
    /**
     * Show user's orders (order history)
     */
    @GetMapping("/my-orders")
    public String showMyOrders(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        List<Order> orders = orderService.getUserOrders();
        model.addAttribute("orders", orders);
        return "order/my-orders";
    }
    
    /**
     * Show order detail
     */
    @GetMapping("/order/{orderNumber}")
    public String showOrderDetail(@PathVariable String orderNumber, Model model) {
        Order order = orderService.getOrderByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        model.addAttribute("order", order);
        return "order/order-detail";
    }
}
