package nhom5.lemanhcuong.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.Book;
import nhom5.lemanhcuong.model.Category;
import nhom5.lemanhcuong.service.BookService;
import nhom5.lemanhcuong.service.CategoryService;
import nhom5.lemanhcuong.service.FileUploadService;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookViewController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final FileUploadService fileUploadService;

    // Hiển thị danh sách sách với phân trang và filter
    @GetMapping
    public String showBookList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestParam(required = false) String keyword,
            Model model) {
        
        List<Book> books;
        
        // Filter by keyword if provided
        if (keyword != null && !keyword.trim().isEmpty()) {
            books = bookService.searchBooksByTitle(keyword);
        }
        // Filter by category if provided
        else if (categoryId != null) {
            books = bookService.getBooksByCategory(categoryId);
        }
        // Filter by price range if provided
        else if (minPrice != null && maxPrice != null) {
            books = bookService.getBooksByPriceRange(minPrice, maxPrice);
        }
        // Get all books
        else {
            books = bookService.getAllBooks();
        }
        
        // Apply sorting
        books = applySorting(books, sortBy);
        
        // Add categories for filter
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("books", books);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedSort", sortBy);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("keyword", keyword);
        
        return "book/list";
    }
    
    // Helper method to apply sorting
    private List<Book> applySorting(List<Book> books, String sortBy) {
        return switch (sortBy) {
            case "price-asc" -> books.stream()
                    .sorted((b1, b2) -> Double.compare(b1.getPrice(), b2.getPrice()))
                    .toList();
            case "price-desc" -> books.stream()
                    .sorted((b1, b2) -> Double.compare(b2.getPrice(), b1.getPrice()))
                    .toList();
            case "title" -> books.stream()
                    .sorted((b1, b2) -> b1.getTitle().compareToIgnoreCase(b2.getTitle()))
                    .toList();
            case "newest" -> books.stream()
                    .sorted((b1, b2) -> Integer.compare(b2.getPublicationYear(), b1.getPublicationYear()))
                    .toList();
            default -> books;
        };
    }

    // Tìm kiếm sách
    @GetMapping("/search")
    public String searchBooks(@RequestParam String keyword, Model model) {
        return "redirect:/books?keyword=" + keyword;
    }

    // Hiển thị form thêm sách
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    // Xử lý thêm sách
    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                         BindingResult result,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }
        
        // Upload ảnh nếu có
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String imageUrl = fileUploadService.saveFile(imageFile);
                book.setImageUrl(imageUrl);
            } catch (IOException e) {
                model.addAttribute("error", "Không thể upload ảnh: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/add";
            }
        }
        
        bookService.addBook(book);
        return "redirect:/books";
    }

    // Hiển thị form sửa sách
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    // Xử lý cập nhật sách
    @PostMapping("/edit/{id}")
    public String updateBook(@PathVariable Long id, 
                            @Valid @ModelAttribute("book") Book book,
                            BindingResult result,
                            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                            Model model) {
        if (result.hasErrors()) {
            book.setId(id);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }
        
        // Upload ảnh mới nếu có
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Xóa ảnh cũ
                Book existingBook = bookService.getBookById(id).orElse(null);
                if (existingBook != null && existingBook.getImageUrl() != null) {
                    fileUploadService.deleteFile(existingBook.getImageUrl());
                }
                
                // Lưu ảnh mới
                String imageUrl = fileUploadService.saveFile(imageFile);
                book.setImageUrl(imageUrl);
            } catch (IOException e) {
                model.addAttribute("error", "Không thể upload ảnh: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/edit";
            }
        }
        
        bookService.updateBook(id, book);
        return "redirect:/books";
    }

    // Xóa sách
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return "redirect:/books";
    }
    
    // API endpoint for AJAX - Add book from admin dashboard
    @PostMapping("/api/add")
    @ResponseBody
    public ResponseEntity<?> addBookApi(
            @RequestParam("title") String title,
            @RequestParam("author") String author,
            @RequestParam(value = "publicationYear", required = false) Integer publicationYear,
            @RequestParam("price") Double price,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        
        try {
            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublicationYear(publicationYear);
            book.setPrice(price);
            
            // Set category if provided
            if (categoryId != null) {
                Category category = categoryService.getCategoryById(categoryId).orElse(null);
                book.setCategory(category);
            }
            
            // Upload image if provided
            if (image != null && !image.isEmpty()) {
                String imageUrl = fileUploadService.saveFile(image);
                book.setImageUrl(imageUrl);
            }
            
            Book savedBook = bookService.addBook(book);
            return ResponseEntity.ok(savedBook);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
    
    // API endpoint for AJAX - Update book from admin dashboard
    @PostMapping("/api/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updateBookApi(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("author") String author,
            @RequestParam(value = "publicationYear", required = false) Integer publicationYear,
            @RequestParam("price") Double price,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        
        try {
            // Get existing book
            Book book = bookService.getBookById(id)
                    .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
            
            // Update book details
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublicationYear(publicationYear);
            book.setPrice(price);
            
            // Update category if provided
            if (categoryId != null) {
                Category category = categoryService.getCategoryById(categoryId).orElse(null);
                book.setCategory(category);
            }
            
            // Update image if new image provided
            if (image != null && !image.isEmpty()) {
                // Delete old image
                if (book.getImageUrl() != null) {
                    fileUploadService.deleteFile(book.getImageUrl());
                }
                
                // Save new image
                String imageUrl = fileUploadService.saveFile(image);
                book.setImageUrl(imageUrl);
            }
            
            Book updatedBook = bookService.updateBook(id, book);
            return ResponseEntity.ok(updatedBook);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
