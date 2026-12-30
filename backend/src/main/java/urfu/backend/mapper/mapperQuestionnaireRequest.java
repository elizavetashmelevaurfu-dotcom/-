package urfu.backend.mapper;

import org.springframework.stereotype.Component;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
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
        filter.setCompletionQuarter(request.completionQuarter());

        filter.setName(request.name() == null || request.name().isBlank() ? null : request.name().trim());
        filter.setNameVisible(request.nameVisible() == null ? Boolean.TRUE : request.nameVisible());
        filter.setMinPrice(request.minPrice());
        filter.setMaxPrice(request.maxPrice());
        filter.setFinanceComment(request.financeComment());
        filter.setMonthlyPayment(request.monthlyPayment());

        filter.setHasDownPayment(request.hasDownPayment());
        filter.setDownPaymentAmount(
                Boolean.TRUE.equals(request.hasDownPayment()) ? request.downPaymentAmount() : null
        );
        filter.setHasMaternityCapital(request.hasMaternityCapital());
        replace(filter.getMortgageApprovalChances(), request.mortgageApprovalChances());
        replace(filter.getMortgageApprovalFactors(), request.mortgageApprovalFactors());

        filter.setActive(request.active() == null ? Boolean.TRUE : request.active());
    }

    public QuestionnaireResponse toResponse(Questionnaire q, boolean exposeName) {
        boolean nameShown = exposeName || !Boolean.FALSE.equals(q.getNameVisible());
        List<MortgageApprovalFactor> approvalFactors = q.getMortgageApprovalFactors() == null
                ? List.of()
                : new ArrayList<>(q.getMortgageApprovalFactors());
        List<String> approvalFactorLabels = approvalFactors.stream()
                .map(MortgageApprovalFactor::getLabel)
                .toList();
        List<MortgageApprovalChance> approvalChances = q.getMortgageApprovalChances() == null
                ? List.of()
                : new ArrayList<>(q.getMortgageApprovalChances());
        List<String> approvalChanceLabels = approvalChances.stream()
                .map(MortgageApprovalChance::getLabel)
                .toList();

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
                q.getCompletionQuarter(),
                q.getMinPrice(),
                q.getMaxPrice(),
                new ArrayList<>(q.getFinanceTools()),
                q.getFinanceComment(),
                q.getMonthlyPayment(),
                q.getHasDownPayment(),
                q.getDownPaymentAmount(),
                q.getHasMaternityCapital(),
                approvalChances,
                approvalChanceLabels,
                approvalFactors,
                approvalFactorLabels,
                !Boolean.FALSE.equals(q.getActive()),
                q.getCreatedAt()
        );
    }

    private static <T> void replace(List<T> target, List<T> source) {
        target.clear();
        if (source != null) target.addAll(source);
    }
}
