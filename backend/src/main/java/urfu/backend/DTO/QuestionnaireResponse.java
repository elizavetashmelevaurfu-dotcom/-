package urfu.backend.DTO;

import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;

import java.time.Instant;
import java.util.List;

public record QuestionnaireResponse(
        Long id,
        String name,
        List<String> cities,
        List<String> districts,
        List<String> metroStations,
        int maxWalkTimeToMetro,
        List<String> apartmentTypes,
        Integer minArea,
        Integer maxArea,
        Integer minFloor,
        Integer maxFloor,
        Renovation renovation,
        String renovationLabel,
        PurchaseTimeframe purchaseTimeframe,
        String purchaseTimeframeLabel,
        Integer minCompletionYear,
        Integer maxCompletionYear,
        Long minPrice,
        Long maxPrice,
        List<String> financeTools,
        String financeComment,
        Long monthlyPayment,
        boolean active,
        Instant createdAt
) {}
