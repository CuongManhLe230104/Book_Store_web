package nhom5.lemanhcuong.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import nhom5.lemanhcuong.model.ChatMessage;
import nhom5.lemanhcuong.model.User;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    // Lấy tất cả tin nhắn của một user, sắp xếp theo thời gian
    List<ChatMessage> findByUserOrderByCreatedAtAsc(User user);
    
    // Lấy tất cả tin nhắn của một user theo userId
    List<ChatMessage> findByUserIdOrderByCreatedAtAsc(Long userId);
    
    // Đếm số tin nhắn chưa đọc từ user (để admin biết)
    Long countByUserIdAndSenderTypeAndIsReadFalse(Long userId, ChatMessage.SenderType senderType);
    
    // Lấy danh sách user có tin nhắn (để admin thấy ai đã nhắn tin)
    @Query("SELECT DISTINCT cm.user FROM ChatMessage cm ORDER BY cm.user.id DESC")
    List<User> findDistinctUsers();
    
    // Đếm tổng số tin nhắn chưa đọc từ tất cả user (cho admin)
    @Query("SELECT COUNT(cm) FROM ChatMessage cm WHERE cm.senderType = 'USER' AND cm.isRead = false")
    Long countUnreadMessagesFromUsers();
    
    // Lấy tin nhắn mới nhất của mỗi user
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.id IN " +
           "(SELECT MAX(cm2.id) FROM ChatMessage cm2 GROUP BY cm2.user.id) " +
           "ORDER BY cm.createdAt DESC")
    List<ChatMessage> findLatestMessagesByUser();
}
