package urfu.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.exciption.InvalidFilterRangeException;
import urfu.backend.exciption.QuestionnaireNotFoundException;
import urfu.backend.service.QuestionnaireFeedService;
import urfu.backend.service.QuestionnaireService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QuestionnaireControllerTest {

    @Mock
    private QuestionnaireService questionnaireService;
    @Mock
    private QuestionnaireFeedService questionnaireFeedService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new QuestionnaireController(questionnaireService, questionnaireFeedService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createReturnsCreatedId() throws Exception {
        when(questionnaireService.create(any(QuestionnaireRequest.class))).thenReturn(42L);

        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest(30, 100))))
                .andExpect(status().isCreated())
                .andExpect(content().string("42"));
    }

    @Test
    void createRejectsInvalidAreaRange() throws Exception {
        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest(100, 50))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("площадь")));

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void createMapsServiceRangeErrorToBadRequest() throws Exception {
        when(questionnaireService.create(any(QuestionnaireRequest.class)))
                .thenThrow(new InvalidFilterRangeException("Минимальная площадь не может быть больше максимальной"));

        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest(30, 100))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("площадь")));
    }

    @Test
    void createRejectsDownPaymentWithoutAmount() throws Exception {
        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(
                                30, 100, true, null, false,
                                List.of(MortgageApprovalChance.MEDIUM),
                                List.of(MortgageApprovalFactor.CREDIT_HISTORY)
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        containsString("сумму первоначального взноса")));

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void createAcceptsNoDownPaymentWithoutAmount() throws Exception {
        when(questionnaireService.create(any(QuestionnaireRequest.class))).thenReturn(42L);

        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(
                                30, 100, false, null, true,
                                List.of(MortgageApprovalChance.UNSURE),
                                List.of(MortgageApprovalFactor.UNSURE)
                        ))))
                .andExpect(status().isCreated());
    }

    @Test
    void createRejectsMissingMortgageApprovalChance() throws Exception {
        mockMvc.perform(post("/api/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(
                                30, 100, true, 500_000L, false,
                                null,
                                List.of(MortgageApprovalFactor.CREDIT_HISTORY)
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        containsString("шансов на одобрение ипотеки")));

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void listReturnsDeveloperFeed() throws Exception {
        when(questionnaireFeedService.listForDevelopers()).thenReturn(List.of(response(5L)));

        mockMvc.perform(get("/api/questionnaire"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].name").value("Анкета"));
    }

    @Test
    void getByIdReturnsNotFoundForMissingQuestionnaire() throws Exception {
        when(questionnaireService.getById(99L)).thenThrow(new QuestionnaireNotFoundException(99L));

        mockMvc.perform(get("/api/questionnaire/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("99")));
    }

    @Test
    void getMatchesReturnsMatchingComplexes() throws Exception {
        when(questionnaireService.getMatchingComplexes(5L)).thenReturn(List.of());

        mockMvc.perform(get("/api/questionnaire/5/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(questionnaireService).getMatchingComplexes(5L);
    }

    @Test
    void updateReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/questionnaire/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest(30, 100))))
                .andExpect(status().isNoContent());

        verify(questionnaireService).update(org.mockito.ArgumentMatchers.eq(7L), any(QuestionnaireRequest.class));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/questionnaire/7"))
                .andExpect(status().isNoContent());

        verify(questionnaireService).delete(7L);
    }

    private static QuestionnaireRequest validRequest(int minArea, int maxArea) {
        return request(
                minArea, maxArea, true, 500_000L, false,
                List.of(MortgageApprovalChance.MEDIUM, MortgageApprovalChance.HIGH),
                List.of(MortgageApprovalFactor.CREDIT_HISTORY)
        );
    }

    private static QuestionnaireRequest request(
            int minArea,
            int maxArea,
            Boolean hasDownPayment,
            Long downPaymentAmount,
            Boolean hasMaternityCapital,
            List<MortgageApprovalChance> chances,
            List<MortgageApprovalFactor> factors
    ) {
        return new QuestionnaireRequest(
                "Анкета",
                true,
                List.of("Екатеринбург"),
                List.of("Центр"),
                List.of("Площадь 1905 года"),
                10,
                List.of("1-комнатная"),
                minArea,
                maxArea,
                1,
                20,
                Renovation.FINISHED,
                PurchaseTimeframe.WITHIN_MONTH,
                2024,
                2026,
                3,
                1_000_000L,
                2_000_000L,
                List.of("Ипотека"),
                "Комментарий",
                30_000L,
                hasDownPayment,
                downPaymentAmount,
                hasMaternityCapital,
                chances,
                factors,
                true
        );
    }

    private static QuestionnaireResponse response(Long id) {
        return new QuestionnaireResponse(
                id,
                "Анкета",
                List.of("Екатеринбург"),
                List.of("Центр"),
                List.of(),
                10,
                List.of("1-комнатная"),
                30,
                100,
                1,
                20,
                Renovation.FINISHED,
                Renovation.FINISHED.getLabel(),
                PurchaseTimeframe.WITHIN_MONTH,
                PurchaseTimeframe.WITHIN_MONTH.getLabel(),
                2024,
                2026,
                3,
                1_000_000L,
                2_000_000L,
                List.of("Ипотека"),
                "Комментарий",
                30_000L,
                true,
                500_000L,
                false,
                List.of(MortgageApprovalChance.MEDIUM),
                List.of("Средние"),
                List.of(MortgageApprovalFactor.CREDIT_HISTORY),
                List.of("Кредитная история"),
                true,
                null
        );
    }
}
