package ra.edu.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.request.ChangePasswordRequest;
import ra.edu.model.dto.request.UserRegister;
import ra.edu.model.dto.request.UserRequest;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.entity.User;
import ra.edu.service.interfacePack.UserService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;
    @GetMapping
    public ResponseEntity<APIResponse<List<User>>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        List<User> users = userService.findAll(role, status);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Lấy danh sách người dùng thành công", users, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<User>> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Tìm thấy người dùng", user, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @PostMapping
    public ResponseEntity<APIResponse<User>> registerUser(@Valid @RequestBody UserRegister userRegister) {
        User newUser = userService.register(userRegister);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new APIResponse<>(true, "Đăng ký người dùng thành công", newUser, HttpStatus.CREATED, LocalDateTime.now().toString())
        );
    }
    @PutMapping("/{id}/role")
    public ResponseEntity<APIResponse<User>> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        User updatedUser = userService.updateRole(id, role);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật quyền người dùng thành công", updatedUser, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<User>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        User updatedUser = userService.updateStatus(id, status);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật trạng thái người dùng thành công", updatedUser, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Xóa người dùng thành công", null, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<User>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest userRequest
    ) {
        User updatedUser = userService.changeProfile(userRequest, id);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật người dùng thành công", updatedUser, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<APIResponse<User>> updatePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest passwordRequest
    ) {
        User updatedUser = userService.changePassword(
                passwordRequest.getNewPassword(),
                passwordRequest.getOldPassword(),
                id
        );
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật mật khẩu thành công", updatedUser, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }

}
