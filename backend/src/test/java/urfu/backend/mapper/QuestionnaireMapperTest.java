package urfu.backend.mapper;

import org.junit.jupiter.api.Test;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;
import urfu.backend.models.Questionnaire;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionnaireMapperTest {

    private final mapperQuestionnaireRequest mapper = new mapperQuestionnaireRequest();

    @Test
    void toEntityCopiesFieldsAndTrimsName() {
        QuestionnaireRequest request = request("  Моя анкета  ", false, List.of("Екатеринбург"));

        Questionnaire entity = mapper.toEntity(request);

        assertThat(entity.getName()).isEqualTo("Моя анкета");
        assertThat(entity.getNameVisible()).isFalse();
        assertThat(entity.getActive()).isFalse();
        assertThat(entity.getCities()).containsExactly("Екатеринбург");
        assertThat(entity.getDistricts()).containsExactly("Центр");
        assertThat(entity.getMetroStations()).containsExactly("Площадь 1905 года");
        assertThat(entity.getApartmentTypes()).containsExactly("1-комнатная", "2-комнатная");
        assertThat(entity.getFinanceTools()).containsExactly("Ипотека");
        assertThat(entity.getMaxWalkTimeToMetro()).isEqualTo(10);
        assertThat(entity.getMinArea()).isEqualTo(30);
        assertThat(entity.getMaxArea()).isEqualTo(100);
        assertThat(entity.getMinFloor()).isEqualTo(1);
        assertThat(entity.getMaxFloor()).isEqualTo(20);
        assertThat(entity.getRenovation()).isEqualTo(Renovation.FINISHED);
        assertThat(entity.getPurchaseTimeframe()).isEqualTo(PurchaseTimeframe.WITHIN_MONTH);
        assertThat(entity.getMinCompletionYear()).isEqualTo(2024);
        assertThat(entity.getMaxCompletionYear()).isEqualTo(2026);
        assertThat(entity.getCompletionQuarter()).isEqualTo(3);
        assertThat(entity.getMinPrice()).isEqualTo(1_000_000L);
        assertThat(entity.getMaxPrice()).isEqualTo(2_000_000L);
        assertThat(entity.getFinanceComment()).isEqualTo("Комментарий");
        assertThat(entity.getMonthlyPayment()).isEqualTo(30_000L);
        assertThat(entity.getHasDownPayment()).isTrue();
        assertThat(entity.getDownPaymentAmount()).isEqualTo(500_000L);
        assertThat(entity.getHasMaternityCapital()).isFalse();
        assertThat(entity.getMortgageApprovalChances()).containsExactly(
                MortgageApprovalChance.MEDIUM,
                MortgageApprovalChance.HIGH
        );
        assertThat(entity.getMortgageApprovalFactors()).containsExactly(
                MortgageApprovalFactor.CREDIT_HISTORY,
                MortgageApprovalFactor.INCOME_LEVEL
        );
    }

    @Test
    void toEntityAppliesDefaultsForOptionalFields() {
        QuestionnaireRequest request = new QuestionnaireRequest(
                "   ",
                null,
                List.of("Екатеринбург"),
                List.of("Центр"),
                null,
                0,
                List.of("1-комнатная"),
                30,
                100,
                1,
                20,
                Renovation.FINISHED,
                PurchaseTimeframe.ASAP,
                2024,
                2026,
                3,
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                false,
                List.of(MortgageApprovalChance.UNSURE),
                null,
                null
        );

        Questionnaire entity = mapper.toEntity(request);

        assertThat(entity.getName()).isNull();
        assertThat(entity.getNameVisible()).isTrue();
        assertThat(entity.getActive()).isTrue();
        assertThat(entity.getMetroStations()).isEmpty();
        assertThat(entity.getFinanceTools()).isEmpty();
        assertThat(entity.getDownPaymentAmount()).isNull();
        assertThat(entity.getMortgageApprovalFactors()).isEmpty();
    }

    @Test
    void updateEntityReplacesCollectionContents() {
        Questionnaire entity = new Questionnaire();
        entity.setCities(new ArrayList<>(List.of("Москва")));
        entity.setDistricts(new ArrayList<>(List.of("Арбат")));
        QuestionnaireRequest request = request("Анкета", true, List.of("Екатеринбург"));

        mapper.updateEntity(entity, request);

        assertThat(entity.getCities()).containsExactly("Екатеринбург");
        assertThat(entity.getDistricts()).containsExactly("Центр");
    }

    @Test
    void toResponseHidesNameWhenItIsNotVisible() {
        Questionnaire entity = new Questionnaire();
        entity.setId(1L);
        entity.setName("Скрытая анкета");
        entity.setNameVisible(false);

        QuestionnaireResponse hidden = mapper.toResponse(entity, false);
        QuestionnaireResponse exposed = mapper.toResponse(entity, true);

        assertThat(hidden.name()).isNull();
        assertThat(exposed.name()).isEqualTo("Скрытая анкета");
    }

    @Test
    void toResponseIncludesMortgageFieldsAndLabels() {
        Questionnaire entity = new Questionnaire();
        entity.setId(1L);
        entity.setHasDownPayment(true);
        entity.setDownPaymentAmount(500_000L);
        entity.setHasMaternityCapital(true);
        entity.setMortgageApprovalChances(List.of(
                MortgageApprovalChance.HIGH,
                MortgageApprovalChance.MEDIUM
        ));
        entity.setMortgageApprovalFactors(List.of(
                MortgageApprovalFactor.OFFICIAL_EMPLOYMENT,
                MortgageApprovalFactor.CREDIT_HISTORY
        ));

        QuestionnaireResponse response = mapper.toResponse(entity, true);

        assertThat(response.hasDownPayment()).isTrue();
        assertThat(response.downPaymentAmount()).isEqualTo(500_000L);
        assertThat(response.hasMaternityCapital()).isTrue();
        assertThat(response.mortgageApprovalChances()).containsExactly(
                MortgageApprovalChance.HIGH,
                MortgageApprovalChance.MEDIUM
        );
        assertThat(response.mortgageApprovalChanceLabels())
                .containsExactly("Высокие", "Средние");
        assertThat(response.mortgageApprovalFactors()).containsExactly(
                MortgageApprovalFactor.OFFICIAL_EMPLOYMENT,
                MortgageApprovalFactor.CREDIT_HISTORY
        );
        assertThat(response.mortgageApprovalFactorLabels())
                .containsExactly("Официальное трудоустройство", "Кредитная история");
    }

    private static QuestionnaireRequest request(String name, Boolean nameVisible, List<String> cities) {
        return new QuestionnaireRequest(
                name,
                nameVisible,
                cities,
                List.of("Центр"),
                List.of("Площадь 1905 года"),
                10,
                List.of("1-комнатная", "2-комнатная"),
                30,
                100,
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
                true,
                500_000L,
                false,
                List.of(MortgageApprovalChance.MEDIUM, MortgageApprovalChance.HIGH),
                List.of(
                        MortgageApprovalFactor.CREDIT_HISTORY,
                        MortgageApprovalFactor.INCOME_LEVEL
                ),
                false
        );
    }
}
