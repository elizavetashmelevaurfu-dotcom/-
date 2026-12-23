package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.UserResponse;
import urfu.backend.exciption.RoleAlreadyAssignedException;
import urfu.backend.models.User;
import urfu.backend.models.UserRole;
import urfu.backend.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse assignRole(UserRole role) {
        User user = getCurrentUser();
        if (user.getRole() != null && user.getRole() != role) {
            throw new RoleAlreadyAssignedException(user.getRole());
        }
        user.setRole(role);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserInfo() {
        return toResponse(getCurrentUser());
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in DB"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
