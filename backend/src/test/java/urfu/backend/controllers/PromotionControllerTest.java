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
import urfu.backend.DTO.PromotionRequest;
import urfu.backend.DTO.PromotionResponse;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.exciption.PromotionNotFoundException;
import urfu.backend.service.PromotionCatalogService;
import urfu.backend.service.PromotionService;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PromotionControllerTest {

    @Mock
    private PromotionService promotionService;
    @Mock
    private PromotionCatalogService catalogService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new PromotionController(promotionService, catalogService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createReturnsCreatedPromotionId() throws Exception {
        UUID id = UUID.randomUUID();
        UUID complexId = UUID.randomUUID();
        when(promotionService.create(any(PromotionRequest.class))).thenReturn(id);

        mockMvc.perform(post("/api/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ипотека 0%%","description":"Квартиры в рассрочку",
                                 "active":true,"residentialComplexId":"%s"}
                                """.formatted(complexId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(id.toString()));
    }

    @Test
    void createRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","description":"Квартиры в рассрочку",
                                 "active":true,"residentialComplexId":"%s"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(promotionService);
    }

    @Test
    void listWithoutCityReturnsActivePromotions() throws Exception {
        when(catalogService.listAllActive()).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/promotions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Ипотека 0%"));

        verify(catalogService).listAllActive();
    }

    @Test
    void listWithCityTrimsCityAndPassesActiveOnlyFlag() throws Exception {
        PromotionResponse response = response();
        when(catalogService.listByCity("Москва", false)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/promotions")
                        .param("city", "  Москва  ")
                        .param("activeOnly", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].complexId").value(response.complexId().toString()));

        verify(catalogService).listByCity("Москва", false);
    }

    @Test
    void getByIdReturnsNotFoundForMissingPromotion() throws Exception {
        UUID id = UUID.randomUUID();
        when(catalogService.getById(id)).thenThrow(new PromotionNotFoundException(id));

        mockMvc.perform(get("/api/promotions/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void activateAndDeactivateChangeState() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/promotions/{id}/activate", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(patch("/api/promotions/{id}/deactivate", id))
                .andExpect(status().isNoContent());

        verify(promotionService).setActive(id, true);
        verify(promotionService).setActive(id, false);
    }

    @Test
    void citiesReturnAvailableCities() throws Exception {
        when(catalogService.listCities()).thenReturn(List.of("Москва", "Екатеринбург"));

        mockMvc.perform(get("/api/promotions/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Москва"))
                .andExpect(jsonPath("$[1]").value("Екатеринбург"));
    }

    @Test
    void serviceAccessDeniedMapsToForbidden() throws Exception {
        UUID id = UUID.randomUUID();
        when(promotionService.create(any(PromotionRequest.class)))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("denied"));

        mockMvc.perform(post("/api/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ипотека","description":"Описание",
                                 "active":true,"residentialComplexId":"%s"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Нет доступа к этому ресурсу"));
    }

    private static PromotionResponse response() {
        return new PromotionResponse(
                UUID.randomUUID(),
                "Ипотека 0%",
                "Квартиры в рассрочку",
                true,
                UUID.randomUUID(),
                "ЖК",
                "Москва",
                false
        );
    }
}
