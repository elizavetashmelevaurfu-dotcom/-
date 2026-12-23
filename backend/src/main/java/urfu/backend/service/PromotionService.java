package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.PromotionRequest;
import urfu.backend.exciption.PromotionNotFoundException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.PromotionMapper;
import urfu.backend.models.Promotion;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.repository.PromotionRepository;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('DEVELOPER')")
public class PromotionService {

    private final PromotionRepository repository;
    private final ResidentialComplexRepository complexRepository;
    private final PromotionMapper mapper;

    @Transactional
    public UUID create(PromotionRequest request) {
        ResidentialComplex complex = complexRepository.findById(request.residentialComplexId())
                .orElseThrow(() -> new ResidentialComplexNotFoundException(request.residentialComplexId()));
        checkOwner(complex);
        return repository.save(mapper.toEntity(request, complex)).getId();
    }

    @Transactional
    public void update(UUID id, PromotionRequest request) {
        Promotion entity = find(id);
        ResidentialComplex complex = complexRepository.findById(request.residentialComplexId())
                .orElseThrow(() -> new ResidentialComplexNotFoundException(request.residentialComplexId()));
        checkOwner(entity.getResidentialComplex());
        checkOwner(complex);
        mapper.updateEntity(entity, request, complex);
    }

    @Transactional
    public void delete(UUID id) {
        Promotion entity = find(id);
        checkOwner(entity.getResidentialComplex());
        repository.delete(entity);
    }

    @Transactional
    public void setActive(UUID id, boolean active) {
        Promotion entity = find(id);
        checkOwner(entity.getResidentialComplex());
        entity.setActive(active);
    }

    private Promotion find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new PromotionNotFoundException(id));
    }

    private void checkOwner(ResidentialComplex complex) {
        if (complex.getOwner() == null) return;
        String current = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!complex.getOwner().getUsername().equals(current)) {
            throw new AccessDeniedException("Вы не владелец этого ЖК");
        }
    }
}
