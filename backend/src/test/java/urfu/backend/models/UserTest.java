package urfu.backend.models;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void userIsEnabledOnlyWhenActive() {
        User user = new User();

        assertThat(user.isEnabled()).isFalse();

        user.setStatus(UserStatus.INACTIVE);
        assertThat(user.isEnabled()).isFalse();

        user.setStatus(UserStatus.ACTIVE);
        assertThat(user.isEnabled()).isTrue();
    }

    @Test
    void accountFlagsAreAlwaysUnrestricted() {
        User user = new User();

        assertThat(user.isAccountNonExpired()).isTrue();
        assertThat(user.isAccountNonLocked()).isTrue();
        assertThat(user.isCredentialsNonExpired()).isTrue();
    }
}
