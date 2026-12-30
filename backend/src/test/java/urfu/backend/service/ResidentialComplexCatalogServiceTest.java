package urfu.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import urfu.backend.DTO.FileRequest;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.InvalidFileException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidentialComplexCatalogServiceTest {

    @Mock
    private ResidentialComplexRepository repository;
    @Mock
    private ResidentialComplexMapper mapper;

    private ResidentialComplexCatalogService service;

    @BeforeEach
    void setUp() {
        service = new ResidentialComplexCatalogService(repository, mapper);
    }

    @Test
    void getByIdReturnsMappedComplex() {
        ResidentialComplex complex = new ResidentialComplex();
        ResidentialComplexResponse response = new ResidentialComplexResponse(
                complex.getId(), "ЖК", "Екатеринбург", null, null, null, null,
                null, null, null, null, null, null, null, null, null,
                false, false, null, null
        );
        when(repository.findById(complex.getId())).thenReturn(Optional.of(complex));
        when(mapper.toResponse(complex)).thenReturn(response);

        assertThat(service.getById(complex.getId())).isSameAs(response);
    }

    @Test
    void getByIdThrowsWhenComplexDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(ResidentialComplexNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getRenderReturnsStoredFile() {
        ResidentialComplex complex = complexWithRender();
        when(repository.findById(complex.getId())).thenReturn(Optional.of(complex));

        FileRequest file = service.getRender(complex.getId());

        assertThat(file.data()).containsExactly(1, 2, 3);
        assertThat(file.filename()).isEqualTo("render.png");
        assertThat(file.contentType()).isEqualTo("image/png");
    }

    @Test
    void getRenderThrowsWhenComplexHasNoRender() {
        ResidentialComplex complex = new ResidentialComplex();
        when(repository.findById(complex.getId())).thenReturn(Optional.of(complex));

        assertThatThrownBy(() -> service.getRender(complex.getId()))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("рендер");
    }

    @Test
    void getPresentationReturnsPdfFile() {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setPresentationPdf(new byte[]{4, 5, 6});
        complex.setPresentationFilename("presentation.pdf");
        when(repository.findById(complex.getId())).thenReturn(Optional.of(complex));

        FileRequest file = service.getPresentation(complex.getId());

        assertThat(file.data()).containsExactly(4, 5, 6);
        assertThat(file.filename()).isEqualTo("presentation.pdf");
        assertThat(file.contentType()).isEqualTo("application/pdf");
    }

    @Test
    void getPresentationThrowsWhenComplexHasNoPresentation() {
        ResidentialComplex complex = new ResidentialComplex();
        when(repository.findById(complex.getId())).thenReturn(Optional.of(complex));

        assertThatThrownBy(() -> service.getPresentation(complex.getId()))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("презентации");
    }

    private static ResidentialComplex complexWithRender() {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setRenderPhoto(new byte[]{1, 2, 3});
        complex.setRenderPhotoFilename("render.png");
        complex.setRenderPhotoContentType("image/png");
        return complex;
    }
}
