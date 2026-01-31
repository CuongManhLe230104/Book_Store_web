package nhom5.lemanhcuong.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.service.UserService;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;
    
    /**
     * Get all users as JSON
     */
    @GetMapping("/list")
    @ResponseBody
    public List<User> getAllUsersJson() {
        return userService.getAllUsers();
    }
    
    /**
     * Get user detail as JSON
     */
    @GetMapping("/{id}/json")
    @ResponseBody
    public User getUserDetailJson(@PathVariable Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    /**
     * Update user roles via AJAX
     */
    @PostMapping("/{id}/update-roles")
    @ResponseBody
    public Map<String, Object> updateUserRoles(@PathVariable Long id, 
                                                @RequestParam Set<String> roles) {
        try {
            userService.updateUserRoles(id, roles);
            return Map.of("success", true, "message", "User roles updated successfully");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }
    
    /**
     * Enable/Disable user via AJAX
     */
    @PostMapping("/{id}/toggle-status")
    @ResponseBody
    public Map<String, Object> toggleUserStatus(@PathVariable Long id) {
        try {
            userService.toggleUserStatus(id);
            return Map.of("success", true, "message", "User status updated successfully");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }
}
