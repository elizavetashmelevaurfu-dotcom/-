package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import urfu.backend.DTO.UserResponse;
import urfu.backend.exciption.RoleAlreadyAssignedException;
import urfu.backend.models.User;
import urfu.backend.models.UserRole;
import urfu.backend.repository.UserRepository;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServiceTest {

    private UserService userService;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("buyer1");
        user.setEmail("buyer@example.com");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities())
        );
        userService = new UserService(fakeUserRepository());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void assignRoleSetsRoleWhenNull() {
        UserResponse response = userService.assignRole(UserRole.BUYER);

        assertEquals(UserRole.BUYER, user.getRole());
        assertEquals(UserRole.BUYER, response.role());
    }

    @Test
    void assignRoleWithSameRoleIsIdempotent() {
        user.setRole(UserRole.DEVELOPER);

        assertDoesNotThrow(() -> userService.assignRole(UserRole.DEVELOPER));
    }

    @Test
    void assignRoleWithDifferentRoleIsRejected() {
        user.setRole(UserRole.DEVELOPER);

        assertThrows(RoleAlreadyAssignedException.class,
                () -> userService.assignRole(UserRole.BUYER));
        assertEquals(UserRole.DEVELOPER, user.getRole());
    }

    /** Простейший фейковый UserRepository без Mockito (не требует Java-агента). */
    private UserRepository fakeUserRepository() {
        return (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByUsername" -> Optional.of(user);
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "FakeUserRepository";
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }
}
