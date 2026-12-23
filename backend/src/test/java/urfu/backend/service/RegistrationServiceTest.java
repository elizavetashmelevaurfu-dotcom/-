package urfu.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import urfu.backend.DTO.RegisterRequest;
import urfu.backend.DTO.RegistrationResponse;
import urfu.backend.exciption.EmailAlreadyExistsException;
import urfu.backend.exciption.UsernameAlreadyExistsException;
import urfu.backend.models.User;
import urfu.backend.models.UserStatus;
import urfu.backend.repository.UserRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private RegistrationService service;

    @BeforeEach
    void setUp() {
        service = new RegistrationService(userRepository, passwordEncoder);
    }

    @Test
    void registerCreatesActiveUserWithoutRole() {
        RegisterRequest request = new RegisterRequest("buyer1", "buyer@example.com", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });

        RegistrationResponse response = service.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getUsername()).isEqualTo("buyer1");
        assertThat(saved.getEmail()).isEqualTo("buyer@example.com");
        assertThat(saved.getPassword()).isEqualTo("encoded-password");
        assertThat(saved.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(saved.getRole()).isNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(response.userId()).isEqualTo(saved.getId());
        assertThat(response.username()).isEqualTo("buyer1");
    }

    @Test
    void registerRejectsExistingEmail() {
        RegisterRequest request = new RegisterRequest("buyer1", "buyer@example.com", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> service.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("buyer@example.com");

        verify(userRepository, never()).save(any());
        verify(userRepository, never()).existsByUsername(any());
    }

    @Test
    void registerRejectsExistingUsername() {
        RegisterRequest request = new RegisterRequest("buyer1", "buyer@example.com", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThatThrownBy(() -> service.register(request))
                .isInstanceOf(UsernameAlreadyExistsException.class)
                .hasMessageContaining("buyer1");

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}
