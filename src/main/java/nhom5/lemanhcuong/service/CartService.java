package nhom5.lemanhcuong.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom5.lemanhcuong.model.Book;
import nhom5.lemanhcuong.model.Cart;
import nhom5.lemanhcuong.model.CartItem;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.repository.ICartItemRepository;
import nhom5.lemanhcuong.repository.ICartRepository;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartService {
    private final ICartRepository cartRepository;
    private final ICartItemRepository cartItemRepository;
    private final BookService bookService;
    private final UserService userService;
    
    /**
     * Lấy giỏ hàng của user, tạo mới nếu chưa có
     */
    public Cart getOrCreateCart(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setItems(new ArrayList<>());
                    return cartRepository.save(newCart);
                });
    }
    
    /**
     * Thêm sách vào giỏ hàng
     */
    public Cart addToCart(String username, Long bookId, int quantity) {
        Cart cart = getOrCreateCart(username);
        
        // Đảm bảo items list được khởi tạo
        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }
        
        Book book = bookService.getBookById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        
        // Kiểm tra xem sách đã có trong giỏ chưa
        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndBookId(cart.getId(), bookId);
        
        if (existingItem.isPresent()) {
            // Nếu đã có thì tăng số lượng
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            // Nếu chưa có thì tạo mới
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .book(book)
                    .quantity(quantity)
                    .price(book.getPrice())
                    .build();
            cart.addItem(newItem);
            cartItemRepository.save(newItem);
        }
        
        return cartRepository.save(cart);
    }
    
    /**
     * Cập nhật số lượng sách trong giỏ
     */
    public Cart updateCartItemQuantity(String username, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(username);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to user");
        }
        
        if (quantity <= 0) {
            cart.removeItem(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        
        return cartRepository.save(cart);
    }
    
    /**
     * Xóa sản phẩm khỏi giỏ hàng
     */
    public Cart removeFromCart(String username, Long cartItemId) {
        Cart cart = getOrCreateCart(username);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to user");
        }
        
        cart.removeItem(item);
        cartItemRepository.delete(item);
        
        return cartRepository.save(cart);
    }
    
    /**
     * Xóa toàn bộ giỏ hàng
     */
    public void clearCart(String username) {
        Cart cart = getOrCreateCart(username);
        List<CartItem> items = new ArrayList<>(cart.getItems());
        for (CartItem item : items) {
            cart.removeItem(item);
            cartItemRepository.delete(item);
        }
        cartRepository.save(cart);
    }
    
    /**
     * Lấy tổng giá trị giỏ hàng
     */
    public double getCartTotal(String username) {
        Cart cart = getOrCreateCart(username);
        return cart.getTotalPrice();
    }
    
    /**
     * Lấy số lượng sản phẩm trong giỏ
     */
    public int getCartItemCount(String username) {
        Cart cart = getOrCreateCart(username);
        return cart.getTotalItems();
    }
}
