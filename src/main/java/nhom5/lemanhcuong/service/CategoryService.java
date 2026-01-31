package nhom5.lemanhcuong.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Category;
import nhom5.lemanhcuong.repository.IBookRepository;
import nhom5.lemanhcuong.repository.ICategoryRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final ICategoryRepository categoryRepository;
    private final IBookRepository bookRepository;
    
    // Lấy tất cả danh mục
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    // Lấy danh mục theo ID
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    // Thêm danh mục mới
    public Category addCategory(Category category) {
        return categoryRepository.save(category);
    }
    
    // Cập nhật danh mục
    public Category updateCategory(Long id, Category updatedCategory) {
        return categoryRepository.findById(id)
            .map(category -> {
                category.setName(updatedCategory.getName());
                return categoryRepository.save(category);
            })
            .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
    }
    
    // Xóa danh mục
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy danh mục với ID: " + id);
        }
        
        // Kiểm tra xem có sản phẩm nào đang thuộc danh mục này không
        long bookCount = bookRepository.countByCategoryId(id);
        if (bookCount > 0) {
            throw new RuntimeException(
                "Không thể xóa danh mục này vì còn " + bookCount + " sản phẩm đang thuộc danh mục này. " +
                "Vui lòng xóa hoặc chuyển các sản phẩm sang danh mục khác trước."
            );
        }
        
        categoryRepository.deleteById(id);
    }
}
