package nhom5.lemanhcuong.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom5.lemanhcuong.model.User;
import nhom5.lemanhcuong.repository.IUserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final IUserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        String provider = userRequest.getClientRegistration().getRegistrationId(); // "google"
        String providerId = oauth2User.getAttribute("sub"); // Google user ID
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");
        
        log.info("OAuth2 Login - Provider: {}, Email: {}, Name: {}", provider, email, name);
        
        // Tìm hoặc tạo user mới
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setUsername(email); // Dùng email làm username
                    newUser.setPassword(""); // OAuth users không cần password, set empty string
                    newUser.setFullName(name);
                    newUser.setProvider(provider);
                    newUser.setProviderId(providerId);
                    newUser.setEnabled(true);
                    newUser.setAccountNonExpired(true);
                    newUser.setAccountNonLocked(true);
                    newUser.setCredentialsNonExpired(true);
                    
                    // Set default role
                    Set<String> roles = new HashSet<>();
                    roles.add("USER");
                    newUser.setRoles(roles);
                    
                    log.info("Creating new OAuth2 user: {}", email);
                    return userRepository.save(newUser);
                });
        
        // Cập nhật thông tin nếu user đã tồn tại
        if (user.getProvider() == null) {
            user.setProvider(provider);
            user.setProviderId(providerId);
        }
        
        if (user.getFullName() == null && name != null) {
            user.setFullName(name);
        }
        
        userRepository.save(user);
        
        return new CustomOAuth2User(oauth2User, user);
    }
}
