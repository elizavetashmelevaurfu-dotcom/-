package urfu.backend.DTO;

import jakarta.validation.constraints.*;

import java.util.List;

public record ResidentialComplexRequest(
        @NotBlank(message = "Название ЖК обязательно")
        String name,

        @NotBlank(message = "Город обязателен")
        String city,

        List<String> metroStations,
        List<String> districts,

        @NotEmpty(message = "Выберите хотя бы один тип квартиры")
        List<String> apartmentTypes,
        List<String> euroFormats,

        @NotNull(message = "Укажите минимальную площадь") @Min(5) @Max(10000)
        Integer minArea,

        @NotNull(message = "Укажите максимальную площадь") @Min(5) @Max(10000)
        Integer maxArea,

        @NotNull(message = "Укажите этажность") @Min(1) @Max(100)
        Integer floor,

        @NotEmpty(message = "Выберите хотя бы один вид отделки")
        List<String> renovationTypes,

        List<String> financialInstruments,

        @NotNull(message = "Укажите год сдачи") @Min(2000) @Max(2100)
        Integer completionYear,

        @NotNull(message = "Укажите квартал сдачи")
        @Min(value = 1, message = "Квартал сдачи должен быть от 1 до 4")
        @Max(value = 4, message = "Квартал сдачи должен быть от 1 до 4")
        Integer completionQuarter,

        boolean removeRender,
        boolean removePresentation
) {}
