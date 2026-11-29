package urfu.backend.mapper;

import org.springframework.stereotype.Component;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.models.Questionnaire;

import java.util.ArrayList;
import java.util.List;

@Component
public class mapperQuestionnaireRequest {

    public Questionnaire toEntity(QuestionnaireRequest request) {
        Questionnaire entity = new Questionnaire();
        updateEntity(entity, request);
        return entity;
    }

    public void updateEntity(Questionnaire filter, QuestionnaireRequest request) {
        replace(filter.getCities(), request.cities());
        replace(filter.getDistricts(), request.districts());
        replace(filter.getMetroStations(), request.metroStations());
        replace(filter.getApartmentTypes(), request.apartmentTypes());
        replace(filter.getFinanceTools(), request.financeTools());

        filter.setMaxWalkTimeToMetro(request.maxWalkTimeToMetro());
        filter.setMinArea(request.minArea());
        filter.setMaxArea(request.maxArea());
        filter.setMinFloor(request.minFloor());
        filter.setMaxFloor(request.maxFloor());
        filter.setRenovation(request.renovation());
        filter.setPurchaseTimeframe(request.purchaseTimeframe());
        filter.setMinCompletionYear(request.minCompletionYear());
        filter.setMaxCompletionYear(request.maxCompletionYear());

        filter.setName(request.name() == null || request.name().isBlank() ? null : request.name().trim());
        filter.setNameVisible(request.nameVisible() == null ? Boolean.TRUE : request.nameVisible());
        filter.setMinPrice(request.minPrice());
        filter.setMaxPrice(request.maxPrice());
        filter.setFinanceComment(request.financeComment());
        filter.setMonthlyPayment(request.monthlyPayment());
        filter.setActive(request.active() == null ? Boolean.TRUE : request.active());
    }

    /**
     * @param exposeName false — анкета показывается застройщику, а клиент скрыл своё имя
     */
    public QuestionnaireResponse toResponse(Questionnaire q, boolean exposeName) {
        boolean nameShown = exposeName || !Boolean.FALSE.equals(q.getNameVisible());
        return new QuestionnaireResponse(
                q.getId(),
                nameShown ? q.getName() : null,
                new ArrayList<>(q.getCities()),
                new ArrayList<>(q.getDistricts()),
                new ArrayList<>(q.getMetroStations()),
                q.getMaxWalkTimeToMetro(),
                new ArrayList<>(q.getApartmentTypes()),
                q.getMinArea(),
                q.getMaxArea(),
                q.getMinFloor(),
                q.getMaxFloor(),
                q.getRenovation(),
                q.getRenovation() == null ? null : q.getRenovation().getLabel(),
                q.getPurchaseTimeframe(),
                q.getPurchaseTimeframe() == null ? null : q.getPurchaseTimeframe().getLabel(),
                q.getMinCompletionYear(),
                q.getMaxCompletionYear(),
                q.getMinPrice(),
                q.getMaxPrice(),
                new ArrayList<>(q.getFinanceTools()),
                q.getFinanceComment(),
                q.getMonthlyPayment(),
                !Boolean.FALSE.equals(q.getActive()),
                q.getCreatedAt()
        );
    }

    private static void replace(List<String> target, List<String> source) {
        target.clear();
        if (source != null) target.addAll(source);
    }
}
