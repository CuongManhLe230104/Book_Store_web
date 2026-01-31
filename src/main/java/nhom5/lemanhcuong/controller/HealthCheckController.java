package nhom5.lemanhcuong.controller;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.service.BookService;
import nhom5.lemanhcuong.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthCheckController {
    
    private final DataSource dataSource;
    private final BookService bookService;
    private final CategoryService categoryService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        
        // Kiểm tra database connection
        try (Connection conn = dataSource.getConnection()) {
            health.put("database", "Connected");
            health.put("databaseUrl", conn.getMetaData().getURL());
            health.put("databaseProduct", conn.getMetaData().getDatabaseProductName());
        } catch (Exception e) {
            health.put("database", "Disconnected");
            health.put("error", e.getMessage());
        }
        
        // Kiểm tra số lượng data
        try {
            long bookCount = bookService.getAllBooks().size();
            long categoryCount = categoryService.getAllCategories().size();
            health.put("bookCount", bookCount);
            health.put("categoryCount", categoryCount);
        } catch (Exception e) {
            health.put("dataError", e.getMessage());
        }
        
        health.put("status", "UP");
        health.put("application", "Book Management System");
        
        return ResponseEntity.ok(health);
    }
}
