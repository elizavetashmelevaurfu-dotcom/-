package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.PromotionResponse;
import urfu.backend.exciption.PromotionNotFoundException;
import urfu.backend.mapper.PromotionMapper;
import urfu.backend.models.Promotion;
import urfu.backend.repository.PromotionRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('BUYER', 'DEVELOPER')")
public class PromotionCatalogService {

    private final PromotionRepository repository;
    private final PromotionMapper mapper;

    @Transactional(readOnly = true)
    public PromotionResponse getById(UUID id) {
        return mapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> listByCity(String city, boolean activeOnly) {
        List<Promotion> result = activeOnly
                ? repository.findByResidentialComplexCityIgnoreCaseAndActiveTrueOrderByTitleAsc(city)
                : repository.findByResidentialComplexCityIgnoreCaseOrderByTitleAsc(city);
        return result.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> listAllActive() {
        return repository.findAll().stream()
                .filter(Promotion::isActive)
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> listCities() {
        return repository.findCitiesWithActivePromotions();
    }

    private Promotion find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new PromotionNotFoundException(id));
    }
}
