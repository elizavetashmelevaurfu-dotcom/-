package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;
import urfu.backend.DTO.ResidentialComplexRequest;
import urfu.backend.exciption.InvalidFileException;
import urfu.backend.exciption.InvalidFilterRangeException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.models.User;
import urfu.backend.repository.ResidentialComplexRepository;
import urfu.backend.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidentialComplexServiceTest {

    @Mock
    private ResidentialComplexRepository repository;
    @Mock
    private ResidentialComplexMapper mapper;
    @Mock
    private UserRepository userRepository;

    private ResidentialComplexService service;
    private User developer;

    @BeforeEach
    void setUp() {
        service = new ResidentialComplexService(repository, mapper, userRepository);
        developer = new User();
        developer.setUsername("developer1");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("developer1", null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createSavesComplexForCurrentUser() {
        ResidentialComplexRequest request = validRequest();
        ResidentialComplex entity = new ResidentialComplex();
        when(mapper.toEntity(request)).thenReturn(entity);
        when(userRepository.findByUsername("developer1")).thenReturn(Optional.of(developer));
        when(repository.save(entity)).thenAnswer(invocation -> {
            entity.setId(UUID.randomUUID());
            return entity;
        });

        UUID id = service.create(request);

        assertThat(id).isEqualTo(entity.getId());
        assertThat(entity.getOwner()).isSameAs(developer);
        assertThat(entity.getCreatedAt()).isNotNull();
    }

    @Test
    void createRejectsInvalidAreaRange() {
        ResidentialComplexRequest request = request(100, 50);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidFilterRangeException.class);

        verifyNoInteractions(repository, mapper, userRepository);
    }

    @Test
    void updateRejectsComplexOfAnotherOwner() {
        ResidentialComplex entity = new ResidentialComplex();
        entity.setOwner(user("developer2"));
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.update(entity.getId(), validRequest()))
                .isInstanceOf(AccessDeniedException.class);

        verify(mapper, never()).updateEntity(any(), any());
    }

    @Test
    void updateThrowsWhenComplexDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, validRequest()))
                .isInstanceOf(ResidentialComplexNotFoundException.class);

        verifyNoInteractions(mapper);
    }

    @Test
    void uploadRenderStoresImage() {
        ResidentialComplex entity = ownedComplex();
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        MockMultipartFile file = new MockMultipartFile(
                "file", "render.png", "image/png", new byte[]{1, 2, 3}
        );

        service.uploadRender(entity.getId(), file);

        assertThat(entity.getRenderPhoto()).containsExactly(1, 2, 3);
        assertThat(entity.getRenderPhotoFilename()).isEqualTo("render.png");
        assertThat(entity.getRenderPhotoContentType()).isEqualTo("image/png");
    }

    @Test
    void uploadRenderRejectsNonImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.txt", "text/plain", "text".getBytes(StandardCharsets.UTF_8)
        );

        assertThatThrownBy(() -> service.uploadRender(UUID.randomUUID(), file))
                .isInstanceOf(InvalidFileException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void uploadRenderRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.png", "image/png", new byte[0]
        );

        assertThatThrownBy(() -> service.uploadRender(UUID.randomUUID(), file))
                .isInstanceOf(InvalidFileException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void uploadRenderRejectsTooLargeFile() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(10L * 1024 * 1024 + 1);

        assertThatThrownBy(() -> service.uploadRender(UUID.randomUUID(), file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("слишком большой");

        verifyNoInteractions(repository);
    }

    @Test
    void uploadRenderRejectsComplexOfAnotherOwner() {
        ResidentialComplex entity = new ResidentialComplex();
        entity.setOwner(user("developer2"));
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        MockMultipartFile file = new MockMultipartFile(
                "file", "render.png", "image/png", new byte[]{1}
        );

        assertThatThrownBy(() -> service.uploadRender(entity.getId(), file))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(entity.getRenderPhoto()).isNull();
    }

    @Test
    void uploadPresentationStoresPdf() {
        ResidentialComplex entity = ownedComplex();
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        MockMultipartFile file = new MockMultipartFile(
                "file", "presentation.pdf", "application/pdf", new byte[]{4, 5, 6}
        );

        service.uploadPresentation(entity.getId(), file);

        assertThat(entity.getPresentationPdf()).containsExactly(4, 5, 6);
        assertThat(entity.getPresentationFilename()).isEqualTo("presentation.pdf");
    }

    @Test
    void uploadPresentationRejectsNonPdf() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "presentation.txt", "text/plain", new byte[]{1}
        );

        assertThatThrownBy(() -> service.uploadPresentation(UUID.randomUUID(), file))
                .isInstanceOf(InvalidFileException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void deleteRenderClearsStoredFile() {
        ResidentialComplex entity = ownedComplex();
        entity.setRenderPhoto(new byte[]{1});
        entity.setRenderPhotoFilename("render.png");
        entity.setRenderPhotoContentType("image/png");
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        service.deleteRender(entity.getId());

        assertThat(entity.getRenderPhoto()).isNull();
        assertThat(entity.getRenderPhotoFilename()).isNull();
        assertThat(entity.getRenderPhotoContentType()).isNull();
    }

    @Test
    void deletePresentationClearsStoredFile() {
        ResidentialComplex entity = ownedComplex();
        entity.setPresentationPdf(new byte[]{1});
        entity.setPresentationFilename("presentation.pdf");
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        service.deletePresentation(entity.getId());

        assertThat(entity.getPresentationPdf()).isNull();
        assertThat(entity.getPresentationFilename()).isNull();
    }

    @Test
    void deleteRemovesOwnedComplex() {
        ResidentialComplex entity = ownedComplex();
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        service.delete(entity.getId());

        verify(repository).delete(entity);
    }

    @Test
    void deleteRemovesComplexFromUsersFavorites() {
        ResidentialComplex entity = ownedComplex();
        User buyer = user("buyer1");
        buyer.getFavoriteComplexes().add(entity);
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(userRepository.findAllByFavoriteComplexId(entity.getId())).thenReturn(List.of(buyer));

        service.delete(entity.getId());

        assertThat(buyer.getFavoriteComplexes()).isEmpty();
        verify(repository).delete(entity);
    }

    private static ResidentialComplexRequest validRequest() {
        return request(30, 100);
    }

    private static ResidentialComplexRequest request(int minArea, int maxArea) {
        return new ResidentialComplexRequest(
                "ЖК «Пример»",
                "Екатеринбург",
                List.of("Площадь 1905 года"),
                List.of("Центр"),
                List.of("1-комнатная"),
                List.of("Евро-2"),
                minArea,
                maxArea,
                20,
                List.of("Чистовая"),
                List.of("Ипотека"),
                2026,
                4,
                5_000_000L,
                10_000_000L,
                false,
                false
        );
    }

    private static User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }

    private static ResidentialComplex ownedComplex() {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setOwner(user("developer1"));
        return complex;
    }
}
