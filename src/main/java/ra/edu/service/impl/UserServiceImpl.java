
package ra.edu.service.impl;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.request.UserLogin;
import ra.edu.model.dto.request.UserRegister;
import ra.edu.model.dto.request.UserRequest;
import ra.edu.model.dto.response.JWTResponse;
import ra.edu.model.entity.BlacklistedToken;
import ra.edu.model.entity.Enrollment;
import ra.edu.model.entity.User;
import ra.edu.model.entity.enumFolder.RoleName;
import ra.edu.repository.BlacklistedTokenRepository;
import ra.edu.repository.EnrollmentRepository;
import ra.edu.repository.UserRepository;
import ra.edu.security.jwt.JWTProvider;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.interfacePack.UserService;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));
    }

    @Override
    public JWTResponse login(UserLogin userLogin) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userLogin.getUsername(),
                            userLogin.getPasswordHash()
                    )
            );

            UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
            String token = jwtProvider.generateToken(user.getUsername());

            return JWTResponse.builder()
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .isActive(user.isActive())
                    .createdAt(user.getCreatedAt())
                    .updatedAt(user.getUpdatedAt())
                    .authorities(user.getAuthorities())
                    .token(token)
                    .build();

        } catch (AuthenticationException e) {
            throw new IllegalArgumentException("Lỗi xác thực: " + e.getMessage());
        }
    }

    @Override
    public User register(UserRegister userRegister) {
        if (userRepository.findByUsername(userRegister.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Tên tài khoản đã tồn tại");
        }

        if (userRepository.findByEmail(userRegister.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        User newUser = new User();
        newUser.setUsername(userRegister.getUsername());
        newUser.setPasswordHash(passwordEncoder.encode(userRegister.getPassword()));
        newUser.setFullName(userRegister.getFullName());
        newUser.setEmail(userRegister.getEmail());
        newUser.setIsActive(true);
        return userRepository.save(newUser);
    }

    @Override
    public User findById(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = (auth != null ? auth.getPrincipal() : null);

        if (!(principal instanceof UserPrincipal)) {
            throw new AccessDeniedException("Bạn chưa xác thực");
        }

        UserPrincipal currentUser = (UserPrincipal) principal;
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));

        if (currentUser.getRole() == RoleName.STUDENT && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Bạn không có quyền truy cập tài khoản này.");
        }
        return targetUser;
    }

    @Override
    public List<User> findAll(String roleName, String status) {
        List<User> users = userRepository.findAll();

        if (roleName != null) {
            try {
                RoleName roleEnum = RoleName.valueOf(roleName.toUpperCase());
                users = users.stream()
                        .filter(user -> user.getRole() == roleEnum)
                        .toList();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Role không hợp lệ. Chỉ chấp nhận: STUDENT, TEACHER, ADMIN.");
            }
        }

        if (status != null) {
            if (status.equalsIgnoreCase("ACTIVE")) {
                users = users.stream().filter(User::getIsActive).toList();
            } else if (status.equalsIgnoreCase("INACTIVE")) {
                users = users.stream().filter(user -> !user.getIsActive()).toList();
            } else {
                throw new IllegalArgumentException("Status không hợp lệ. Chỉ chấp nhận: ACTIVE, INACTIVE.");
            }
        }

        return users;
    }

    @Override
    public User updateRole(Long id, String roleName) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));
        RoleName roleEnum = RoleName.valueOf(roleName.toUpperCase());
        user.setRole(roleEnum);
        return userRepository.save(user);
    }

    @Override
    public User updateStatus(Long id, String status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));

        if (status.equalsIgnoreCase("ACTIVE")) {
            user.setIsActive(true);
        } else if (status.equalsIgnoreCase("INACTIVE")) {
            user.setIsActive(false);
        } else {
            throw new IllegalArgumentException("Status không hợp lệ. Chỉ chấp nhận: ACTIVE, INACTIVE.");
        }
        return userRepository.save(user);
    }

    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));
        if (user.getRole() == RoleName.ADMIN) {
            throw new IllegalArgumentException("Khong thể xóa tài khoản Admin");
        }else if (user.getRole() == RoleName.TEACHER) {
            throw new IllegalArgumentException("Khong thể xóa tài khoản Giảng viên");
        }
        userRepository.delete(user);
    }

    @Override
    public User getCurrentUser(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập");
        }

        UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
        if (!userPrincipal.getId().equals(id)) {
            throw new AccessDeniedException("Bạn không có quyền truy cập tài khoản này.");
        }

        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));
    }
    @Override
    public User changeProfile(UserRequest userRequest, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + userId));
        user.setFullName(userRequest.getFullName());
        user.setEmail(userRequest.getEmail());
        user.setUsername(userRequest.getUsername());
        return userRepository.save(user);
    }
    @Override
    public List<User> findAllUserRegisteredCourse(Long courseId) {
        return enrollmentRepository.findAll().stream()
                .filter(enrollment -> enrollment.getCourse().getId().equals(courseId))
                .map(Enrollment::getStudent)
                .collect(Collectors.toList());
    }
    @Override
    public User changePassword(String newPassword, String oldPassword, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + userId));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng");
        }
        user.setPasswordHash(encoder.encode(newPassword));
        userRepository.save(user);
        return user;
    }

    @Override
    @Transactional
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token không được để trống");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (blacklistedTokenRepository.findByToken(token).isPresent()) {
            throw new IllegalArgumentException("Token đã bị thu hồi trước đó");
        }
        if (!jwtProvider.validateToken(token)) {
            throw new IllegalArgumentException("Token không hợp lệ hoặc đã hết hạn");
        }
        blacklistedTokenRepository.save(BlacklistedToken.builder().token(token).build());
    }
}
