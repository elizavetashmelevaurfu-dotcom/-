package urfu.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import urfu.backend.DTO.PromotionResponse;
import urfu.backend.exciption.PromotionNotFoundException;
import urfu.backend.mapper.PromotionMapper;
import urfu.backend.models.Promotion;
import urfu.backend.repository.PromotionRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionCatalogServiceTest {

    @Mock
    private PromotionRepository repository;
    @Mock
    private PromotionMapper mapper;

    private PromotionCatalogService service;

    @BeforeEach
    void setUp() {
        service = new PromotionCatalogService(repository, mapper);
    }

    @Test
    void getByIdReturnsMappedPromotion() {
        Promotion promotion = new Promotion();
        PromotionResponse response = response();
        when(repository.findById(promotion.getId())).thenReturn(Optional.of(promotion));
        when(mapper.toResponse(promotion)).thenReturn(response);

        assertThat(service.getById(promotion.getId())).isSameAs(response);
    }

    @Test
    void getByIdThrowsWhenPromotionDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(PromotionNotFoundException.class);
    }

    @Test
    void listByCityUsesActiveOnlyQueryWhenRequested() {
        Promotion promotion = new Promotion();
        PromotionResponse response = response();
        when(repository.findByResidentialComplexCityIgnoreCaseAndActiveTrueOrderByTitleAsc("Москва"))
                .thenReturn(List.of(promotion));
        when(mapper.toResponse(promotion)).thenReturn(response);

        assertThat(service.listByCity("Москва", true)).containsExactly(response);
    }

    @Test
    void listByCityIncludesInactivePromotionsWhenNotActiveOnly() {
        Promotion promotion = new Promotion();
        PromotionResponse response = response();
        when(repository.findByResidentialComplexCityIgnoreCaseOrderByTitleAsc("Москва"))
                .thenReturn(List.of(promotion));
        when(mapper.toResponse(promotion)).thenReturn(response);

        assertThat(service.listByCity("Москва", false)).containsExactly(response);
    }

    @Test
    void listAllActiveFiltersInactivePromotions() {
        Promotion active = new Promotion();
        Promotion inactive = new Promotion();
        inactive.setActive(false);
        PromotionResponse response = response();
        when(repository.findAll()).thenReturn(List.of(active, inactive));
        when(mapper.toResponse(active)).thenReturn(response);

        List<PromotionResponse> result = service.listAllActive();

        assertThat(result).containsExactly(response);
        verify(mapper, never()).toResponse(inactive);
    }

    @Test
    void listCitiesDelegatesToRepository() {
        when(repository.findCitiesWithActivePromotions()).thenReturn(List.of("Москва", "Екатеринбург"));

        assertThat(service.listCities()).containsExactly("Москва", "Екатеринбург");
    }

    private static PromotionResponse response() {
        return new PromotionResponse(
                UUID.randomUUID(),
                "Ипотека 0%",
                "Квартиры в рассрочку",
                true,
                UUID.randomUUID(),
                "ЖК",
                "Москва",
                false
        );
    }
}
