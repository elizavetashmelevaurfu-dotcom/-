package urfu.backend.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRoleTest {

    @Test
    void nullRoleHasNoAuthorities() {
        User user = new User();

        assertTrue(user.getAuthorities().isEmpty());
    }

    @Test
    void buyerRoleMapsToRoleBuyer() {
        User user = new User();
        user.setRole(UserRole.BUYER);

        assertEquals("ROLE_BUYER", user.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void developerRoleMapsToRoleDeveloper() {
        User user = new User();
        user.setRole(UserRole.DEVELOPER);

        assertEquals("ROLE_DEVELOPER", user.getAuthorities().iterator().next().getAuthority());
    }
}
