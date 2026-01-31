package nhom5.lemanhcuong.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.service.BookService;
import nhom5.lemanhcuong.service.CategoryService;
import nhom5.lemanhcuong.service.UserService;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {
    
    private final BookService bookService;
    private final CategoryService categoryService;
    private final UserService userService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalBooks = bookService.getAllBooks().size();
        long totalCategories = categoryService.getAllCategories().size();
        long totalUsers = userService.getAllUsers().size();
        
        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("recentBooks", bookService.getAllBooks().stream().limit(5).toList());
        model.addAttribute("categories", categoryService.getAllCategories());
        
        return "admin/dashboard";
    }
}
