package urfu.backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.service.FavoriteService;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class FavoriteControllerTest {

    @Mock
    private FavoriteService favoriteService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FavoriteController(favoriteService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listReturnsFavoriteComplexes() throws Exception {
        when(favoriteService.listFavorites()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("ЖК «Пример»"));
    }

    @Test
    void addFavoriteReturnsNoContent() throws Exception {
        UUID complexId = UUID.randomUUID();

        mockMvc.perform(post("/api/favorites/{complexId}", complexId))
                .andExpect(status().isNoContent());

        verify(favoriteService).addFavorite(complexId);
    }

    @Test
    void removeFavoriteReturnsNoContent() throws Exception {
        UUID complexId = UUID.randomUUID();

        mockMvc.perform(delete("/api/favorites/{complexId}", complexId))
                .andExpect(status().isNoContent());

        verify(favoriteService).removeFavorite(complexId);
    }

    @Test
    void listWhenAccessDeniedMapsToForbidden() throws Exception {
        when(favoriteService.listFavorites()).thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingComplexMapsToNotFound() throws Exception {
        UUID complexId = UUID.randomUUID();
        doThrow(new ResidentialComplexNotFoundException(complexId))
                .when(favoriteService).addFavorite(complexId);

        mockMvc.perform(post("/api/favorites/{complexId}", complexId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private static ResidentialComplexResponse response() {
        return new ResidentialComplexResponse(
                UUID.randomUUID(),
                "ЖК «Пример»",
                "Екатеринбург",
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                30,
                100,
                20,
                List.of(),
                List.of(),
                2026,
                4,
                5_000_000L,
                10_000_000L,
                false,
                false,
                null,
                null
        );
    }
}
