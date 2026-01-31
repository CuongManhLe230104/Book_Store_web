package nhom5.lemanhcuong.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Cart;
import nhom5.lemanhcuong.service.CartService;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    
    /**
     * Lấy giỏ hàng hiện tại
     */
    @GetMapping
    public ResponseEntity<Cart> getCart(Authentication authentication) {
        String username = authentication.getName();
        Cart cart = cartService.getOrCreateCart(username);
        return ResponseEntity.ok(cart);
    }
    
    /**
     * Thêm sản phẩm vào giỏ
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") int quantity,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Cart cart = cartService.addToCart(username, bookId, quantity);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Added to cart successfully");
            response.put("cartItemCount", cart.getTotalItems());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Cập nhật số lượng sản phẩm
     */
    @PutMapping("/update/{itemId}")
    public ResponseEntity<?> updateQuantity(
            @PathVariable Long itemId,
            @RequestParam int quantity,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Cart cart = cartService.updateCartItemQuantity(username, itemId, quantity);
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Xóa sản phẩm khỏi giỏ
     */
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<?> removeFromCart(
            @PathVariable Long itemId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Cart cart = cartService.removeFromCart(username, itemId);
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Xóa toàn bộ giỏ hàng
     */
    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(Authentication authentication) {
        try {
            String username = authentication.getName();
            cartService.clearCart(username);
            return ResponseEntity.ok("Cart cleared successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Lấy số lượng sản phẩm trong giỏ
     */
    @GetMapping("/count")
    public ResponseEntity<Integer> getCartCount(Authentication authentication) {
        String username = authentication.getName();
        int count = cartService.getCartItemCount(username);
        return ResponseEntity.ok(count);
    }
}
