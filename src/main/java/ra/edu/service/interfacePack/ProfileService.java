package ra.edu.service.interfacePack;

import ra.edu.model.dto.request.UserRequest;
import ra.edu.model.entity.User;

interface ProfileService {
    User updateProfile(UserRequest request, Long userId);
    boolean changePassword(String oldPass, String newPass, Long userId);
}