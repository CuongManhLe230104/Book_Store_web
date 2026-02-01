package nhom5.lemanhcuong.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.ChatMessage;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.repository.ChatMessageRepository;
import nhom5.lemanhcuong.repository.IUserRepository;

@Service
@RequiredArgsConstructor
public class ChatService {
    
    private final ChatMessageRepository chatMessageRepository;
    private final IUserRepository userRepository;
    
    /**
     * User gửi tin nhắn
     */
    @Transactional
    public ChatMessage sendUserMessage(Long userId, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        ChatMessage chatMessage = ChatMessage.builder()
                .user(user)
                .message(message)
                .senderType(ChatMessage.SenderType.USER)
                .isRead(false)
                .build();
        
        return chatMessageRepository.save(chatMessage);
    }
    
    /**
     * Admin gửi tin nhắn reply
     */
    @Transactional
    public ChatMessage sendAdminMessage(Long userId, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        ChatMessage chatMessage = ChatMessage.builder()
                .user(user)
                .message(message)
                .senderType(ChatMessage.SenderType.ADMIN)
                .isRead(false)
                .build();
        
        return chatMessageRepository.save(chatMessage);
    }
    
    /**
     * Lấy tất cả tin nhắn của một user
     */
    public List<ChatMessage> getUserMessages(Long userId) {
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId);
    }
    
    /**
     * Đánh dấu tin nhắn đã đọc
     */
    @Transactional
    public void markMessagesAsRead(Long userId, ChatMessage.SenderType senderType) {
        List<ChatMessage> messages = chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId);
        messages.stream()
                .filter(msg -> msg.getSenderType() == senderType && !msg.getIsRead())
                .forEach(msg -> msg.setIsRead(true));
        chatMessageRepository.saveAll(messages);
    }
    
    /**
     * Lấy danh sách user có tin nhắn (cho admin)
     */
    public List<User> getUsersWithMessages() {
        return chatMessageRepository.findDistinctUsers();
    }
    
    /**
     * Đếm tin nhắn chưa đọc cho admin
     */
    public Long getUnreadMessagesCount() {
        return chatMessageRepository.countUnreadMessagesFromUsers();
    }
    
    /**
     * Lấy tin nhắn mới nhất của mỗi user kèm số tin chưa đọc
     */
    public List<Map<String, Object>> getLatestMessagesByUser() {
        List<ChatMessage> latestMessages = chatMessageRepository.findLatestMessagesByUser();
        return latestMessages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", msg.getUser().getId());
            map.put("userName", msg.getUser().getFullName());
            map.put("email", msg.getUser().getEmail());
            map.put("lastMessage", msg.getMessage());
            map.put("lastMessageTime", msg.getCreatedAt());
            map.put("senderType", msg.getSenderType());
            map.put("unreadCount", chatMessageRepository.countByUserIdAndSenderTypeAndIsReadFalse(
                    msg.getUser().getId(), ChatMessage.SenderType.USER));
            return map;
        }).toList();
    }
}
