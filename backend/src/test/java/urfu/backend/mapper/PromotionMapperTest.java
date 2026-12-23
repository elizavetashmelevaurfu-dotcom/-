package urfu.backend.mapper;

import org.junit.jupiter.api.Test;
import urfu.backend.DTO.PromotionRequest;
import urfu.backend.DTO.PromotionResponse;
import urfu.backend.models.Promotion;
import urfu.backend.models.ResidentialComplex;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionMapperTest {

    private final PromotionMapper mapper = new PromotionMapper();

    @Test
    void toEntityCopiesRequestAndComplex() {
        ResidentialComplex complex = complex("render.png");
        PromotionRequest request = new PromotionRequest(
                "Ипотека 0%", "Квартиры в рассрочку", true, complex.getId()
        );

        Promotion entity = mapper.toEntity(request, complex);

        assertThat(entity.getTitle()).isEqualTo("Ипотека 0%");
        assertThat(entity.getDescription()).isEqualTo("Квартиры в рассрочку");
        assertThat(entity.isActive()).isTrue();
        assertThat(entity.getResidentialComplex()).isSameAs(complex);
    }

    @Test
    void toResponseIncludesComplexData() {
        ResidentialComplex complex = complex("render.png");
        Promotion entity = new Promotion();
        entity.setId(UUID.randomUUID());
        entity.setTitle("Ипотека 0%");
        entity.setDescription("Квартиры в рассрочку");
        entity.setActive(true);
        entity.setResidentialComplex(complex);

        PromotionResponse response = mapper.toResponse(entity);

        assertThat(response.id()).isEqualTo(entity.getId());
        assertThat(response.title()).isEqualTo("Ипотека 0%");
        assertThat(response.active()).isTrue();
        assertThat(response.complexId()).isEqualTo(complex.getId());
        assertThat(response.complexName()).isEqualTo("ЖК");
        assertThat(response.complexCity()).isEqualTo("Екатеринбург");
        assertThat(response.hasRender()).isTrue();
    }

    @Test
    void toResponseReportsMissingRender() {
        ResidentialComplex complex = complex(null);
        Promotion entity = new Promotion();
        entity.setResidentialComplex(complex);

        assertThat(mapper.toResponse(entity).hasRender()).isFalse();
    }

    private static ResidentialComplex complex(String renderFilename) {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setName("ЖК");
        complex.setCity("Екатеринбург");
        complex.setRenderPhotoFilename(renderFilename);
        return complex;
    }
}
