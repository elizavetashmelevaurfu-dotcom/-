package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;
import urfu.backend.exciption.InvalidFilterRangeException;
import urfu.backend.exciption.QuestionnaireNotFoundException;
import urfu.backend.mapper.mapperQuestionnaireRequest;
import urfu.backend.models.Questionnaire;
import urfu.backend.models.User;
import urfu.backend.repository.QuestionnaireRepository;
import urfu.backend.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionnaireServiceTest {

    @Mock
    private QuestionnaireRepository questionnaireRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private mapperQuestionnaireRequest mapper;
    @Mock
    private ResidentialComplexMatchService complexMatchService;

    private QuestionnaireService service;
    private User buyer;

    @BeforeEach
    void setUp() {
        service = new QuestionnaireService(
                questionnaireRepository, userRepository, mapper, complexMatchService
        );
        buyer = new User();
        buyer.setUsername("buyer1");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("buyer1", null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createSavesQuestionnaireForCurrentUser() {
        QuestionnaireRequest request = validRequest();
        Questionnaire entity = new Questionnaire();
        when(mapper.toEntity(request)).thenReturn(entity);
        when(userRepository.findByUsername("buyer1")).thenReturn(Optional.of(buyer));
        when(questionnaireRepository.save(entity)).thenAnswer(invocation -> {
            entity.setId(42L);
            return entity;
        });

        Long id = service.create(request);

        assertThat(id).isEqualTo(42L);
        assertThat(entity.getUser()).isSameAs(buyer);
        assertThat(entity.getCreatedAt()).isNotNull();
    }

    @Test
    void createRejectsInvalidRangesBeforeSaving() {
        assertThatThrownBy(() -> service.create(validRequestWithRanges(100, 50, 1, 10, 2024, 2025)))
                .isInstanceOf(InvalidFilterRangeException.class);
        assertThatThrownBy(() -> service.create(validRequestWithRanges(10, 50, 10, 1, 2024, 2025)))
                .isInstanceOf(InvalidFilterRangeException.class);
        assertThatThrownBy(() -> service.create(validRequestWithRanges(10, 50, 1, 10, 2025, 2024)))
                .isInstanceOf(InvalidFilterRangeException.class);

        verifyNoInteractions(questionnaireRepository, userRepository, mapper);
    }

    @Test
    void getByIdReturnsOwnQuestionnaire() {
        Questionnaire entity = questionnaireOf(buyer);
        QuestionnaireResponse response = response(1L, "Моя анкета");
        when(questionnaireRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity, true)).thenReturn(response);

        QuestionnaireResponse result = service.getById(1L);

        assertThat(result).isSameAs(response);
    }

    @Test
    void getByIdRejectsQuestionnaireOfAnotherUser() {
        User other = new User();
        other.setUsername("buyer2");
        Questionnaire entity = questionnaireOf(other);
        when(questionnaireRepository.findById(1L)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(AccessDeniedException.class);

        verify(mapper, never()).toResponse(any(), anyBoolean());
    }

    @Test
    void getByIdThrowsWhenQuestionnaireDoesNotExist() {
        when(questionnaireRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(QuestionnaireNotFoundException.class)
                .hasMessageContaining("99");

        verifyNoInteractions(mapper);
    }

    @Test
    void deleteOwnQuestionnaireCallsRepository() {
        Questionnaire entity = questionnaireOf(buyer);
        when(questionnaireRepository.findById(7L)).thenReturn(Optional.of(entity));

        service.delete(7L);

        verify(questionnaireRepository).delete(entity);
    }

    @Test
    void listMyReturnsMappedQuestionnaires() {
        Questionnaire entity = questionnaireOf(buyer);
        QuestionnaireResponse response = response(1L, "Моя анкета");
        when(questionnaireRepository.findByUserUsernameOrderByIdDesc("buyer1"))
                .thenReturn(List.of(entity));
        when(mapper.toResponse(entity, true)).thenReturn(response);

        List<QuestionnaireResponse> result = service.listMy();

        assertThat(result).containsExactly(response);
    }

    @Test
    void getMatchingComplexesChecksOwnershipAndDelegates() {
        Questionnaire entity = questionnaireOf(buyer);
        when(questionnaireRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(complexMatchService.findMatches(entity)).thenReturn(List.of());

        assertThat(service.getMatchingComplexes(1L)).isEmpty();

        verify(complexMatchService).findMatches(entity);
    }

    @Test
    void getMatchingComplexesRejectsQuestionnaireOfAnotherUser() {
        User other = new User();
        other.setUsername("buyer2");
        Questionnaire entity = questionnaireOf(other);
        when(questionnaireRepository.findById(1L)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.getMatchingComplexes(1L))
                .isInstanceOf(AccessDeniedException.class);

        verify(complexMatchService, never()).findMatches(any());
    }

    @Test
    void updateRejectsInvalidRangeBeforeLookingUpQuestionnaire() {
        QuestionnaireRequest request = validRequestWithRanges(100, 50, 1, 10, 2024, 2025);

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(InvalidFilterRangeException.class);

        verifyNoInteractions(questionnaireRepository, mapper);
    }

    private static QuestionnaireRequest validRequest() {
        return validRequestWithRanges(30, 100, 1, 20, 2024, 2026);
    }

    private static QuestionnaireRequest validRequestWithRanges(
            int minArea, int maxArea, int minFloor, int maxFloor,
            int minYear, int maxYear) {
        return new QuestionnaireRequest(
                "Моя анкета",
                true,
                List.of("Екатеринбург"),
                List.of("Центр"),
                List.of("Площадь 1905 года"),
                10,
                List.of("1-комнатная"),
                minArea,
                maxArea,
                minFloor,
                maxFloor,
                Renovation.FINISHED,
                PurchaseTimeframe.WITHIN_MONTH,
                minYear,
                maxYear,
                3,
                1_000_000L,
                2_000_000L,
                List.of("Ипотека"),
                "Комментарий",
                30_000L,
                true,
                500_000L,
                false,
                List.of(MortgageApprovalChance.MEDIUM, MortgageApprovalChance.HIGH),
                List.of(MortgageApprovalFactor.CREDIT_HISTORY),
                true
        );
    }

    private static Questionnaire questionnaireOf(User user) {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(1L);
        questionnaire.setUser(user);
        return questionnaire;
    }

    private static QuestionnaireResponse response(Long id, String name) {
        return new QuestionnaireResponse(
                id,
                name,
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
