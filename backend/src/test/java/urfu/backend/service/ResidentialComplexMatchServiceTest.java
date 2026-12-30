package urfu.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.domain.Renovation;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.Questionnaire;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidentialComplexMatchServiceTest {

    @Mock
    private ResidentialComplexRepository complexRepository;

    private ResidentialComplexMatchService service;
    private Questionnaire questionnaire;
    private ResidentialComplex complex;

    @BeforeEach
    void setUp() {
        service = new ResidentialComplexMatchService(
                complexRepository,
                new ResidentialComplexMapper()
        );
        questionnaire = questionnaire();
        complex = complex("ЖК «Пример»");
    }

    @Test
    void matchesWhenAllCriteriaMatch() {
        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void rejectsComplexInAnotherCity() {
        complex.setCity("Москва");

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void cityComparisonIgnoresCaseAndSpaces() {
        questionnaire.setCities(List.of("  ЕКАТЕРИНБУРГ  "));
        complex.setCity("екатеринбург");

        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void rejectsComplexWithoutCommonDistrict() {
        complex.setDistricts(List.of("Уралмаш"));

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void matchesSeveralApartmentTypesByAnyIntersection() {
        questionnaire.setApartmentTypes(List.of("1к квартира", "Евро 2к"));
        complex.setApartmentTypes(List.of("1к квартира"));
        complex.setEuroFormats(List.of());

        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void rejectsComplexWithoutMatchingApartmentType() {
        questionnaire.setApartmentTypes(List.of("Евро 2к"));
        complex.setApartmentTypes(List.of("1к квартира"));
        complex.setEuroFormats(List.of());

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void renovationMatchesAliasesFromDifferentForms() {
        questionnaire.setRenovation(Renovation.PRE_FINISHING);
        complex.setRenovationTypes(List.of("Предчистовая"));

        assertThat(service.matches(questionnaire, complex)).isTrue();

        questionnaire.setRenovation(Renovation.PRE_FINISHING);
        complex.setRenovationTypes(List.of("Предчистовая «белая коробка»"));
        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void finishedRenovationDoesNotMatchPreFinishing() {
        questionnaire.setRenovation(Renovation.FINISHED);
        complex.setRenovationTypes(List.of("Предчистовая"));

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void financeToolMatchesIfAtLeastOneCommonValue() {
        questionnaire.setFinanceTools(List.of("Рассрочка"));
        complex.setFinancialInstruments(List.of("Ипотека", "Рассрочка"));

        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void rejectsComplexWithoutCommonFinanceTool() {
        questionnaire.setFinanceTools(List.of("Военная ипотека"));
        complex.setFinancialInstruments(List.of("Ипотека", "Рассрочка"));

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void emptyFinanceToolsDoNotRestrictSelection() {
        questionnaire.setFinanceTools(List.of());

        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void completionYearMustBeInQuestionnaireRangeAndQuarterMustBeValid() {
        questionnaire.setMinCompletionYear(2024);
        questionnaire.setMaxCompletionYear(2026);
        complex.setCompletionYear(2025);
        complex.setCompletionQuarter(3);
        assertThat(service.matches(questionnaire, complex)).isTrue();

        complex.setCompletionYear(2027);
        assertThat(service.matches(questionnaire, complex)).isFalse();

        complex.setCompletionYear(2025);
        complex.setCompletionQuarter(5);
        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void completionQuarterMustMatchQuestionnaire() {
        questionnaire.setCompletionQuarter(2);
        complex.setCompletionQuarter(3);

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void oldQuestionnaireWithoutQuarterAcceptsAnyValidQuarter() {
        questionnaire.setCompletionQuarter(null);
        complex.setCompletionQuarter(4);

        assertThat(service.matches(questionnaire, complex)).isTrue();
    }

    @Test
    void areaRangesMustOverlap() {
        questionnaire.setMinArea(30);
        questionnaire.setMaxArea(100);
        complex.setMinArea(100);
        complex.setMaxArea(200);
        assertThat(service.matches(questionnaire, complex)).isTrue();

        complex.setMinArea(101);
        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void priceRangesMustOverlap() {
        questionnaire.setMinPrice(5_000_000L);
        questionnaire.setMaxPrice(10_000_000L);
        complex.setMinPrice(10_000_000L);
        complex.setMaxPrice(12_000_000L);
        assertThat(service.matches(questionnaire, complex)).isTrue();

        complex.setMinPrice(10_000_001L);
        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void complexWithoutPriceDoesNotMatchQuestionnaireWithBudget() {
        questionnaire.setMinPrice(5_000_000L);
        questionnaire.setMaxPrice(10_000_000L);
        complex.setMinPrice(null);
        complex.setMaxPrice(null);

        assertThat(service.matches(questionnaire, complex)).isFalse();
    }

    @Test
    void findMatchesFiltersAndSortsByName() {
        ResidentialComplex matchingB = complex("ЖК Бета");
        ResidentialComplex matchingA = complex("ЖК Альфа");
        ResidentialComplex other = complex("ЖК Другой");
        other.setCity("Москва");
        when(complexRepository.findAll()).thenReturn(List.of(matchingB, other, matchingA));

        List<ResidentialComplexResponse> result = service.findMatches(questionnaire);

        assertThat(result).extracting(ResidentialComplexResponse::name)
                .containsExactly("ЖК Альфа", "ЖК Бета");
    }

    private static Questionnaire questionnaire() {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setCities(List.of("Екатеринбург"));
        questionnaire.setDistricts(List.of("Центр"));
        questionnaire.setApartmentTypes(List.of("2к квартира", "Евро 2к"));
        questionnaire.setMinArea(30);
        questionnaire.setMaxArea(100);
        questionnaire.setRenovation(Renovation.FINISHED);
        questionnaire.setMinCompletionYear(2024);
        questionnaire.setMaxCompletionYear(2026);
        questionnaire.setCompletionQuarter(3);
        questionnaire.setMinPrice(5_000_000L);
        questionnaire.setMaxPrice(10_000_000L);
        questionnaire.setFinanceTools(List.of("Ипотека"));
        return questionnaire;
    }

    private static ResidentialComplex complex(String name) {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(java.util.UUID.randomUUID());
        complex.setName(name);
        complex.setCity("Екатеринбург");
        complex.setDistricts(List.of("Центр"));
        complex.setApartmentTypes(List.of("2к квартира"));
        complex.setEuroFormats(List.of("Евро 2к"));
        complex.setMinArea(40);
        complex.setMaxArea(80);
        complex.setRenovationTypes(List.of("Чистовая"));
        complex.setFinancialInstruments(List.of("Ипотека", "Рассрочка"));
        complex.setCompletionYear(2025);
        complex.setCompletionQuarter(3);
        complex.setMinPrice(6_000_000L);
        complex.setMaxPrice(9_000_000L);
        return complex;
    }
}
