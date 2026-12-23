package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import urfu.backend.DTO.PromotionRequest;
import urfu.backend.exciption.PromotionNotFoundException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.PromotionMapper;
import urfu.backend.models.Promotion;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.models.User;
import urfu.backend.repository.PromotionRepository;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionRepository repository;
    @Mock
    private ResidentialComplexRepository complexRepository;
    @Mock
    private PromotionMapper mapper;

    private PromotionService service;

    @BeforeEach
    void setUp() {
        service = new PromotionService(repository, complexRepository, mapper);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("developer1", null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createSavesPromotionForOwnComplex() {
        ResidentialComplex complex = complex("developer1");
        PromotionRequest request = request(complex.getId());
        Promotion promotion = new Promotion();
        promotion.setId(UUID.randomUUID());
        when(complexRepository.findById(complex.getId())).thenReturn(Optional.of(complex));
        when(mapper.toEntity(request, complex)).thenReturn(promotion);
        when(repository.save(promotion)).thenReturn(promotion);

        UUID id = service.create(request);

        assertThat(id).isEqualTo(promotion.getId());
    }

    @Test
    void createRejectsComplexOfAnotherDeveloper() {
        ResidentialComplex complex = complex("developer2");
        PromotionRequest request = request(complex.getId());
        when(complexRepository.findById(complex.getId())).thenReturn(Optional.of(complex));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AccessDeniedException.class);

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(mapper);
    }

    @Test
    void createThrowsWhenComplexDoesNotExist() {
        UUID complexId = UUID.randomUUID();
        when(complexRepository.findById(complexId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(complexId)))
                .isInstanceOf(ResidentialComplexNotFoundException.class);

        verifyNoInteractions(repository, mapper);
    }

    @Test
    void updateChangesPromotionAndMovesItToAnotherOwnedComplex() {
        ResidentialComplex oldComplex = complex("developer1");
        ResidentialComplex newComplex = complex("developer1");
        Promotion promotion = promotion(oldComplex);
        PromotionRequest request = request(newComplex.getId());
        when(repository.findById(promotion.getId())).thenReturn(Optional.of(promotion));
        when(complexRepository.findById(newComplex.getId())).thenReturn(Optional.of(newComplex));

        service.update(promotion.getId(), request);

        verify(mapper).updateEntity(promotion, request, newComplex);
    }

    @Test
    void setActiveChangesStateAfterOwnershipCheck() {
        ResidentialComplex complex = complex("developer1");
        Promotion promotion = promotion(complex);
        when(repository.findById(promotion.getId())).thenReturn(Optional.of(promotion));

        service.setActive(promotion.getId(), false);

        assertThat(promotion.isActive()).isFalse();
    }

    @Test
    void setActiveRejectsPromotionOfAnotherDeveloper() {
        Promotion promotion = promotion(complex("developer2"));
        when(repository.findById(promotion.getId())).thenReturn(Optional.of(promotion));

        assertThatThrownBy(() -> service.setActive(promotion.getId(), false))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(promotion.isActive()).isTrue();
    }

    @Test
    void deleteThrowsWhenPromotionDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(PromotionNotFoundException.class)
                .hasMessageContaining(id.toString());

        verify(repository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    private static PromotionRequest request(UUID complexId) {
        return new PromotionRequest("Ипотека 0%", "Квартиры в рассрочку", true, complexId);
    }

    private static ResidentialComplex complex(String ownerUsername) {
        User owner = new User();
        owner.setUsername(ownerUsername);
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setOwner(owner);
        return complex;
    }

    private static Promotion promotion(ResidentialComplex complex) {
        Promotion promotion = new Promotion();
        promotion.setId(UUID.randomUUID());
        promotion.setResidentialComplex(complex);
        promotion.setActive(true);
        return promotion;
    }
}
