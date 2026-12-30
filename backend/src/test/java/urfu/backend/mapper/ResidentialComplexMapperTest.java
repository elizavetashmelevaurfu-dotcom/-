package urfu.backend.mapper;

import org.junit.jupiter.api.Test;
import urfu.backend.DTO.ResidentialComplexRequest;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.models.ResidentialComplex;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResidentialComplexMapperTest {

    private final ResidentialComplexMapper mapper = new ResidentialComplexMapper();

    @Test
    void toEntityCopiesAllFields() {
        ResidentialComplexRequest request = request(false, false);

        ResidentialComplex entity = mapper.toEntity(request);

        assertThat(entity.getName()).isEqualTo("ЖК «Пример»");
        assertThat(entity.getCity()).isEqualTo("Екатеринбург");
        assertThat(entity.getMetroStations()).containsExactly("Площадь 1905 года");
        assertThat(entity.getDistricts()).containsExactly("Центр");
        assertThat(entity.getApartmentTypes()).containsExactly("1-комнатная");
        assertThat(entity.getEuroFormats()).containsExactly("Евро-2");
        assertThat(entity.getRenovationTypes()).containsExactly("Чистовая");
        assertThat(entity.getFinancialInstruments()).containsExactly("Ипотека");
        assertThat(entity.getMinArea()).isEqualTo(30);
        assertThat(entity.getMaxArea()).isEqualTo(100);
        assertThat(entity.getFloor()).isEqualTo(20);
        assertThat(entity.getCompletionYear()).isEqualTo(2026);
        assertThat(entity.getCompletionQuarter()).isEqualTo(4);
        assertThat(entity.getMinPrice()).isEqualTo(5_000_000L);
        assertThat(entity.getMaxPrice()).isEqualTo(10_000_000L);
    }

    @Test
    void toResponseReportsFilePresenceAndNames() {
        ResidentialComplex entity = new ResidentialComplex();
        entity.setRenderPhotoFilename("render.png");
        entity.setPresentationFilename("presentation.pdf");
        entity.setCompletionQuarter(2);
        entity.setMinPrice(5_000_000L);
        entity.setMaxPrice(10_000_000L);

        ResidentialComplexResponse response = mapper.toResponse(entity);

        assertThat(response.hasRender()).isTrue();
        assertThat(response.renderFilename()).isEqualTo("render.png");
        assertThat(response.hasPresentation()).isTrue();
        assertThat(response.presentationFilename()).isEqualTo("presentation.pdf");
        assertThat(response.completionQuarter()).isEqualTo(2);
        assertThat(response.minPrice()).isEqualTo(5_000_000L);
        assertThat(response.maxPrice()).isEqualTo(10_000_000L);
    }

    @Test
    void updateEntityRemovesFilesWhenRequested() {
        ResidentialComplex entity = new ResidentialComplex();
        entity.setRenderPhoto(new byte[]{1});
        entity.setRenderPhotoFilename("render.png");
        entity.setRenderPhotoContentType("image/png");
        entity.setPresentationPdf(new byte[]{2});
        entity.setPresentationFilename("presentation.pdf");

        mapper.updateEntity(entity, request(true, true));

        assertThat(entity.getRenderPhoto()).isNull();
        assertThat(entity.getRenderPhotoFilename()).isNull();
        assertThat(entity.getRenderPhotoContentType()).isNull();
        assertThat(entity.getPresentationPdf()).isNull();
        assertThat(entity.getPresentationFilename()).isNull();
    }

    private static ResidentialComplexRequest request(boolean removeRender, boolean removePresentation) {
        return new ResidentialComplexRequest(
                "ЖК «Пример»",
                "Екатеринбург",
                List.of("Площадь 1905 года"),
                List.of("Центр"),
                List.of("1-комнатная"),
                List.of("Евро-2"),
                30,
                100,
                20,
                List.of("Чистовая"),
                List.of("Ипотека"),
                2026,
                4,
                5_000_000L,
                10_000_000L,
                removeRender,
                removePresentation
        );
    }
}
