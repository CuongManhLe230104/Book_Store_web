package nhom5.lemanhcuong.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.service.OrderService;

@Controller
@RequiredArgsConstructor
public class OrderViewController {
    
    private final OrderService orderService;
    
    @GetMapping("/my-orders")
    public String myOrders(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("orders", orderService.getUserOrders());
        return "order/my-orders";
    }
    
    @GetMapping("/order/{orderNumber}")
    public String orderDetail(@PathVariable String orderNumber, Model model) {
        return orderService.getOrderByOrderNumber(orderNumber)
                .map(order -> {
                    model.addAttribute("order", order);
                    return "order/order-detail";
                })
                .orElse("redirect:/my-orders");
    }
}
