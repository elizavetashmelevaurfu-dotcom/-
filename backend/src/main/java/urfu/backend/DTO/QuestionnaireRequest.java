package urfu.backend.DTO;

import jakarta.validation.constraints.*;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;

import java.util.List;

public record QuestionnaireRequest(

        @Size(max = 100, message = "Имя не длиннее 100 символов")
        String name,

        Boolean nameVisible,

        @NotEmpty(message = "Укажите хотя бы один город")
        List<String> cities,

        @NotEmpty(message = "Укажите хотя бы один район")
        List<String> districts,

        List<String> metroStations,

        int maxWalkTimeToMetro,

        @NotEmpty(message = "Выберите хотя бы один тип квартиры")
        List<String> apartmentTypes,

        @NotNull(message = "Укажите минимальную площадь") @Min(5) @Max(3000)
        Integer minArea,

        @NotNull(message = "Укажите максимальную площадь") @Min(5) @Max(3000)
        Integer maxArea,

        @NotNull @Min(1) @Max(100)
        Integer minFloor,

        @NotNull @Min(1) @Max(100)
        Integer maxFloor,

        @NotNull(message = "Выберите вид отделки")
        Renovation renovation,

        @NotNull(message = "Выберите срок приобретения")
        PurchaseTimeframe purchaseTimeframe,

        @NotNull @Min(2019) @Max(2040)
        Integer minCompletionYear,

        @NotNull @Min(2019) @Max(2040)
        Integer maxCompletionYear,

        @NotNull(message = "Укажите квартал сдачи")
        @Min(value = 1, message = "Квартал сдачи должен быть от 1 до 4")
        @Max(value = 4, message = "Квартал сдачи должен быть от 1 до 4")
        Integer completionQuarter,

        @PositiveOrZero Long minPrice,
        @PositiveOrZero Long maxPrice,

        List<String> financeTools,

        @Size(max = 500, message = "Комментарий не длиннее 500 символов")
        String financeComment,

        @PositiveOrZero Long monthlyPayment,

        @NotNull(message = "Укажите, есть ли первоначальный взнос")
        Boolean hasDownPayment,

        @Positive(message = "Сумма первоначального взноса должна быть больше 0")
        Long downPaymentAmount,

        @NotNull(message = "Укажите, есть ли материнский капитал")
        Boolean hasMaternityCapital,

        @NotEmpty(message = "Выберите хотя бы один вариант оценки шансов на одобрение ипотеки")
        List<MortgageApprovalChance> mortgageApprovalChances,

        @NotEmpty(message = "Выберите хотя бы один фактор, влияющий на одобрение ипотеки")
        List<MortgageApprovalFactor> mortgageApprovalFactors,

        Boolean active
) {
    @AssertTrue(message = "Минимальная площадь не может быть больше максимальной")
    public boolean isAreaRangeValid() {
        return minArea == null || maxArea == null || minArea <= maxArea;
    }

    @AssertTrue(message = "Минимальный этаж не может быть больше максимального")
    public boolean isFloorRangeValid() {
        return minFloor == null || maxFloor == null || minFloor <= maxFloor;
    }

    @AssertTrue(message = "Год начала сдачи не может быть больше года окончания")
    public boolean isYearRangeValid() {
        return minCompletionYear == null || maxCompletionYear == null
                || minCompletionYear <= maxCompletionYear;
    }

    @AssertTrue(message = "Минимальный бюджет не может быть больше максимального")
    public boolean isPriceRangeValid() {
        return minPrice == null || maxPrice == null || minPrice <= maxPrice;
    }

    @AssertTrue(message = "Укажите сумму первоначального взноса, если он есть")
    public boolean isDownPaymentAmountValid() {
        return !Boolean.TRUE.equals(hasDownPayment) || downPaymentAmount != null;
    }
}
