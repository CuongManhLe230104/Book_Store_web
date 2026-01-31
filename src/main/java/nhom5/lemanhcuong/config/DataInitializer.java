package nhom5.lemanhcuong.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.service.UserService;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserService userService;
    
    @Override
    public void run(String... args) throws Exception {
        // Tạo tài khoản admin mặc định nếu chưa tồn tại
        if (!userService.existsByUsername("admin")) {
            Set<String> roles = new HashSet<>();
            roles.add("ADMIN");
            roles.add("USER");
            
            User admin = User.builder()
                    .username("admin")
                    .email("admin@bookstore.com")
                    .password("admin123")
                    .fullName("Administrator")
                    .phoneNumber("+84 123 456 789")
                    .roles(roles)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            
            userService.registerUser(admin);
            log.info("=================================================================");
            log.info("ADMIN ACCOUNT CREATED SUCCESSFULLY!");
            log.info("Username: admin");
            log.info("Password: admin123");
            log.info("Email: admin@bookstore.com");
            log.info("=================================================================");
        } else {
            log.info("Admin account already exists.");
        }
    }
}
