package urfu.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.multipart.MultipartFile;
import urfu.backend.DTO.FileRequest;
import urfu.backend.DTO.ResidentialComplexRequest;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.exciption.InvalidFileException;
import urfu.backend.service.ResidentialComplexCatalogService;
import urfu.backend.service.ResidentialComplexService;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ResidentialComplexControllerTest {

    @Mock
    private ResidentialComplexService service;
    @Mock
    private ResidentialComplexCatalogService catalogService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ResidentialComplexController(service, catalogService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createReturnsCreatedId() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.create(any(ResidentialComplexRequest.class))).thenReturn(id);

        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(id.toString()));
    }

    @Test
    void getByIdReturnsComplex() throws Exception {
        UUID id = UUID.randomUUID();
        when(catalogService.getById(id)).thenReturn(response(id));

        mockMvc.perform(get("/api/complexes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ЖК «Пример»"))
                .andExpect(jsonPath("$.city").value("Екатеринбург"))
                .andExpect(jsonPath("$.completionQuarter").value(4));
    }

    @Test
    void createRejectsMissingCompletionQuarter() throws Exception {
        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Укажите квартал сдачи")));

        verifyNoInteractions(service);
    }

    @Test
    void createRejectsCompletionQuarterOutOfRange() throws Exception {
        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(5))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        containsString("Квартал сдачи должен быть от 1 до 4")));

        verifyNoInteractions(service);
    }

    @Test
    void createRejectsInvalidPriceRange() throws Exception {
        mockMvc.perform(post("/api/complexes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                request(4, 10_000_000L, 5_000_000L)
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("стоимость")));

        verifyNoInteractions(service);
    }

    @Test
    void getRenderReturnsImageFile() throws Exception {
        UUID id = UUID.randomUUID();
        when(catalogService.getRender(id))
                .thenReturn(new FileRequest(new byte[]{1, 2, 3}, "render.png", "image/png"));

        mockMvc.perform(get("/api/complexes/{id}/render", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("render.png")))
                .andExpect(content().bytes(new byte[]{1, 2, 3}));
    }

    @Test
    void getRenderMapsMissingFileToBadRequest() throws Exception {
        UUID id = UUID.randomUUID();
        when(catalogService.getRender(id))
                .thenThrow(new InvalidFileException("У ЖК нет рендера"));

        mockMvc.perform(get("/api/complexes/{id}/render", id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("У ЖК нет рендера"));
    }

    @Test
    void uploadRenderReturnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "render.png", "image/png", new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/api/complexes/{id}/render", id).file(file))
                .andExpect(status().isNoContent());

        verify(service).uploadRender(eq(id), any(MultipartFile.class));
    }

    @Test
    void deleteRenderReturnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/complexes/{id}/render", id))
                .andExpect(status().isNoContent());

        verify(service).deleteRender(id);
    }

    @Test
    void getPresentationReturnsPdfFile() throws Exception {
        UUID id = UUID.randomUUID();
        when(catalogService.getPresentation(id))
                .thenReturn(new FileRequest(new byte[]{4, 5}, "presentation.pdf", "application/pdf"));

        mockMvc.perform(get("/api/complexes/{id}/presentation", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("presentation.pdf")))
                .andExpect(content().bytes(new byte[]{4, 5}));
    }

    private static ResidentialComplexRequest validRequest() {
        return request(4);
    }

    private static ResidentialComplexRequest request(Integer completionQuarter) {
        return request(completionQuarter, 5_000_000L, 10_000_000L);
    }

    private static ResidentialComplexRequest request(
            Integer completionQuarter, Long minPrice, Long maxPrice
    ) {
        return new ResidentialComplexRequest(
                "ЖК «Пример»",
                "Екатеринбург",
                List.of("Площадь 1905 года"),
                List.of("Центр"),
                List.of("1-комнатная"),
                List.of("Евро-2"),
                30,
                100,
                20,
                List.of("Чистовая"),
                List.of("Ипотека"),
                2026,
                completionQuarter,
                minPrice,
                maxPrice,
                false,
                false
        );
    }

    private static ResidentialComplexResponse response(UUID id) {
        return new ResidentialComplexResponse(
                id,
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
