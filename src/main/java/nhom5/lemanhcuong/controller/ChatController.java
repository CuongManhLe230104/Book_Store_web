package nhom5.lemanhcuong.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.ChatMessage;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.repository.IUserRepository;
import nhom5.lemanhcuong.service.ChatService;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    
    private final ChatService chatService;
    private final IUserRepository userRepository;
    
    /**
     * User gửi tin nhắn
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(
            Principal principal,
            @RequestParam String message) {
        
        if (principal == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "User not authenticated");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        ChatMessage chatMessage = chatService.sendUserMessage(user.getId(), message);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Message sent successfully");
        response.put("data", Map.of(
                "id", chatMessage.getId(),
                "message", chatMessage.getMessage(),
                "senderType", chatMessage.getSenderType(),
                "createdAt", chatMessage.getCreatedAt()
        ));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Admin gửi tin nhắn reply
     */
    @PostMapping("/admin/send")
    public ResponseEntity<Map<String, Object>> sendAdminMessage(
            @RequestParam Long userId,
            @RequestParam String message) {
        
        ChatMessage chatMessage = chatService.sendAdminMessage(userId, message);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Message sent successfully");
        response.put("data", Map.of(
                "id", chatMessage.getId(),
                "message", chatMessage.getMessage(),
                "senderType", chatMessage.getSenderType(),
                "createdAt", chatMessage.getCreatedAt()
        ));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Lấy tất cả tin nhắn của user hiện tại
     */
    @GetMapping("/messages")
    public ResponseEntity<Map<String, Object>> getMyMessages(Principal principal) {
        if (principal == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "User not authenticated");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<ChatMessage> messages = chatService.getUserMessages(user.getId());
        
        // Đánh dấu tin nhắn từ admin là đã đọc
        chatService.markMessagesAsRead(user.getId(), ChatMessage.SenderType.ADMIN);
        
        List<Map<String, Object>> messageList = messages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("message", msg.getMessage());
            map.put("senderType", msg.getSenderType().toString());
            map.put("createdAt", msg.getCreatedAt().toString());
            map.put("isRead", msg.getIsRead());
            return map;
        }).toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", messageList);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Admin: Lấy tin nhắn của một user cụ thể
     */
    @GetMapping("/admin/messages/{userId}")
    public ResponseEntity<Map<String, Object>> getUserMessages(@PathVariable Long userId) {
        List<ChatMessage> messages = chatService.getUserMessages(userId);
        
        // Đánh dấu tin nhắn từ user là đã đọc
        chatService.markMessagesAsRead(userId, ChatMessage.SenderType.USER);
        
        List<Map<String, Object>> messageList = messages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("message", msg.getMessage());
            map.put("senderType", msg.getSenderType().toString());
            map.put("createdAt", msg.getCreatedAt().toString());
            map.put("isRead", msg.getIsRead());
            return map;
        }).toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", messageList);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Admin: Lấy danh sách user có tin nhắn
     */
    @GetMapping("/admin/users")
    public ResponseEntity<Map<String, Object>> getUsersWithMessages() {
        List<Map<String, Object>> userList = chatService.getLatestMessagesByUser();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", userList);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Admin: Đếm tin nhắn chưa đọc
     */
    @GetMapping("/admin/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount() {
        Long count = chatService.getUnreadMessagesCount();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", count);
        
        return ResponseEntity.ok(response);
    }
}
