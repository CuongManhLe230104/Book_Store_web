package nhom5.lemanhcuong.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import nhom5.lemanhcuong.model.Category;

@Repository 
public interface ICategoryRepository extends JpaRepository<Category, Long> { 
} 
