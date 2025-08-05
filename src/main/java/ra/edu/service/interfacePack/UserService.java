package ra.edu.service.interfacePack;

import ra.edu.model.dto.request.UserLogin;
import ra.edu.model.dto.request.UserRegister;
import ra.edu.model.dto.request.UserRequest;
import ra.edu.model.dto.response.JWTResponse;
import ra.edu.model.entity.User;
import java.util.List;
public interface UserService {
    User findByUsername(String username);
    JWTResponse login(UserLogin userLogin);
    User register(UserRegister userRegister);
    User findById(Long id);
    List<User> findAll(String roleName,String status);
    User updateRole(Long id, String roleName);
    User updateStatus(Long id, String status);
    void delete(Long id);
    User getCurrentUser(Long id);
    List<User> findAllUserRegisteredCourse(Long courseId);
    User getUserById(Long id);
    User changeProfile(UserRequest userRequest, Long userId);
    User changePassword(String newPassword,String oldPassword,Long userId);
    void logout(String token);
}