package nhom5.lemanhcuong.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Book;
import nhom5.lemanhcuong.repository.IBookRepository;
import nhom5.lemanhcuong.repository.ICartItemRepository;
import nhom5.lemanhcuong.repository.IOrderItemRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {
    private final IBookRepository bookRepository;
    private final ICartItemRepository cartItemRepository;
    private final IOrderItemRepository orderItemRepository;
    
    // Lấy tất cả sách
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    // Lấy sách theo ID
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }
    
    // Thêm sách mới
    public Book addBook(Book book) {
        return bookRepository.save(book);
    }
    
    // Cập nhật sách
    public Book updateBook(Long id, Book updatedBook) {
        return bookRepository.findById(id)
            .map(book -> {
                book.setTitle(updatedBook.getTitle());
                book.setAuthor(updatedBook.getAuthor());
                book.setPublicationYear(updatedBook.getPublicationYear());
                book.setPrice(updatedBook.getPrice());
                book.setCategory(updatedBook.getCategory());
                if (updatedBook.getImageUrl() != null) {
                    book.setImageUrl(updatedBook.getImageUrl());
                }
                return bookRepository.save(book);
            })
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sách với ID: " + id));
    }
    
    // Xóa sách
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sách với ID: " + id);
        }
        
        // Kiểm tra xem sách có trong giỏ hàng không
        long cartItemCount = cartItemRepository.countByBookId(id);
        if (cartItemCount > 0) {
            throw new RuntimeException(
                "Không thể xóa sách này vì đang có " + cartItemCount + " mục trong giỏ hàng của khách. " +
                "Vui lòng đợi khách hàng xóa khỏi giỏ hoặc hoàn tất đơn hàng."
            );
        }
        
        // Kiểm tra xem sách có trong đơn hàng không
        long orderItemCount = orderItemRepository.countByBookId(id);
        if (orderItemCount > 0) {
            throw new RuntimeException(
                "Không thể xóa sách này vì đã có " + orderItemCount + " đơn hàng chứa sản phẩm này. " +
                "Sách này đã được bán nên không thể xóa để đảm bảo tính toàn vẹn dữ liệu lịch sử đơn hàng."
            );
        }
        
        bookRepository.deleteById(id);
    }
    
    // Tìm kiếm sách theo tên
    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }
    
    // Tìm kiếm sách theo tác giả
    public List<Book> searchBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }
    
    // Tìm sách theo category
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId);
    }
    
    // Tìm sách theo khoảng giá
    public List<Book> getBooksByPriceRange(double minPrice, double maxPrice) {
        return bookRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    // Tìm sách theo năm xuất bản
    public List<Book> getBooksByYear(int year) {
        return bookRepository.findByPublicationYear(year);
    }
    
    // Sắp xếp sách theo giá tăng dần
    public List<Book> sortBooksByPriceAsc() {
        return bookRepository.findAllByOrderByPriceAsc();
    }
    
    // Sắp xếp sách theo giá giảm dần
    public List<Book> sortBooksByPriceDesc() {
        return bookRepository.findAllByOrderByPriceDesc();
    }
}
    