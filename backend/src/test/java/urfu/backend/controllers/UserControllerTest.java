package urfu.backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import urfu.backend.DTO.UserResponse;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.exciption.RoleAlreadyAssignedException;
import urfu.backend.models.UserRole;
import urfu.backend.service.UserService;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void meReturnsCurrentUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.getCurrentUserInfo())
                .thenReturn(new UserResponse(
                        userId, "buyer1", "buyer@example.com", UserRole.BUYER, Set.of()
                ));

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.role").value("BUYER"));
    }

    @Test
    void assignRoleReturnsUpdatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.assignRole(UserRole.BUYER))
                .thenReturn(new UserResponse(
                        userId, "buyer1", "buyer@example.com", UserRole.BUYER, Set.of()
                ));

        mockMvc.perform(patch("/api/users/me/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"BUYER"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("BUYER"));

        verify(userService).assignRole(UserRole.BUYER);
    }

    @Test
    void assignRoleReturnsConflictWhenRoleCannotBeChanged() throws Exception {
        when(userService.assignRole(UserRole.BUYER))
                .thenThrow(new RoleAlreadyAssignedException(UserRole.DEVELOPER));

        mockMvc.perform(patch("/api/users/me/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"BUYER"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void assignRoleRejectsUnknownRole() throws Exception {
        mockMvc.perform(patch("/api/users/me/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"ADMIN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"));
    }
}
