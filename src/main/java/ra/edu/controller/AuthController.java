package ra.edu.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.request.UserLogin;
import ra.edu.model.dto.request.UserRegister;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.dto.response.JWTResponse;
import ra.edu.model.entity.User;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.impl.CourseServiceImp;
import ra.edu.service.impl.UserServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserServiceImpl userService;
    @Autowired
    private CourseServiceImp courseService;
    @PostMapping("/register")
    public ResponseEntity<APIResponse<User>> registerUser(@Valid @RequestBody UserRegister userRegister){
        User newUser = userService.register(userRegister);
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Register user successfully!", newUser, HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
    @PostMapping("/login")
    public ResponseEntity<APIResponse<JWTResponse>> login(@Valid @RequestBody UserLogin userLogin){
        JWTResponse user = userService.login(userLogin);
        return ResponseEntity.status(HttpStatus.OK).body(new APIResponse<>(true, "Login successfully!", user, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<User>> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(new APIResponse<>(true, "User found successfully!", user, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @PostMapping("/verify")
    public ResponseEntity<?> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Chưa đăng nhập");
        }

        UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
        return ResponseEntity.ok(userPrincipal);
    }
    @GetMapping("/me")
    public ResponseEntity<APIResponse<User>> getInformationCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }
        User user = userService.findById(((UserPrincipal) auth.getPrincipal()).getId());
        return ResponseEntity.ok(new APIResponse<>(true, "User found successfully!", user, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        userService.logout(token);
        return ResponseEntity.ok("Logout thành công và token đã bị thu hồi!");
    }

}
