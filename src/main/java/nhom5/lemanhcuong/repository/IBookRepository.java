package nhom5.lemanhcuong.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import nhom5.lemanhcuong.model.Book;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {
    // Tìm kiếm sách theo tên (không phân biệt hoa thường)
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    // Tìm kiếm sách theo tác giả
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    // Tìm sách theo category
    List<Book> findByCategoryId(Long categoryId);
    
    // Đếm số lượng sách theo category
    long countByCategoryId(Long categoryId);
    
    // Tìm sách theo khoảng giá
    List<Book> findByPriceBetween(double minPrice, double maxPrice);
    
    // Tìm sách theo năm xuất bản
    List<Book> findByPublicationYear(int year);
    
    // Tìm tất cả sách và sắp xếp theo giá tăng dần
    List<Book> findAllByOrderByPriceAsc();
    
    // Tìm tất cả sách và sắp xếp theo giá giảm dần
    List<Book> findAllByOrderByPriceDesc();
} 
