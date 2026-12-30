package urfu.backend.DTO;

import java.util.List;
import java.util.UUID;

/** Ответ без бинарных данных: файлы скачиваются отдельными запросами /render и /presentation. */
public record ResidentialComplexResponse(
        UUID id,
        String name,
        String city,
        List<String> metroStations,
        List<String> districts,
        List<String> apartmentTypes,
        List<String> euroFormats,
        Integer minArea,
        Integer maxArea,
        Integer floor,
        List<String> renovationTypes,
        List<String> financialInstruments,
        Integer completionYear,
        Integer completionQuarter,
        Long minPrice,
        Long maxPrice,
        boolean hasRender,
        boolean hasPresentation,
        String renderFilename,
        String presentationFilename
) {}
