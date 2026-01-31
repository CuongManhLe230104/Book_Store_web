package nhom5.lemanhcuong.controller;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.service.BookService;
import nhom5.lemanhcuong.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class HomeController {
    
    private final BookService bookService;
    private final CategoryService categoryService;
    
    @GetMapping("/")
    public String home(Model model) {
        // Lấy 8 sách mới nhất
        List<nhom5.lemanhcuong.model.Book> recentBooks = bookService.getAllBooks()
                .stream()
                .limit(8)
                .collect(Collectors.toList());
        
        // Lấy tất cả categories
        List<nhom5.lemanhcuong.model.Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("recentBooks", recentBooks);
        model.addAttribute("categories", categories);
        model.addAttribute("totalBooks", bookService.getAllBooks().size());
        model.addAttribute("totalCategories", categories.size());
        
        return "home/index";
    }
}
