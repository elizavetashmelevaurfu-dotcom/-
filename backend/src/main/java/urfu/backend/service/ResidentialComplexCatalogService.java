package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.FileRequest;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.InvalidFileException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('BUYER', 'DEVELOPER')")
public class ResidentialComplexCatalogService {

    private final ResidentialComplexRepository repository;
    private final ResidentialComplexMapper mapper;

    @Transactional(readOnly = true)
    public ResidentialComplexResponse getById(UUID id) {
        return mapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public FileRequest getRender(UUID id) {
        ResidentialComplex entity = find(id);
        if (entity.getRenderPhoto() == null) {
            throw new InvalidFileException("У ЖК нет рендера");
        }
        return new FileRequest(
                entity.getRenderPhoto(),
                entity.getRenderPhotoFilename(),
                entity.getRenderPhotoContentType()
        );
    }

    @Transactional(readOnly = true)
    public FileRequest getPresentation(UUID id) {
        ResidentialComplex entity = find(id);
        if (entity.getPresentationPdf() == null) {
            throw new InvalidFileException("У ЖК нет презентации");
        }
        return new FileRequest(
                entity.getPresentationPdf(),
                entity.getPresentationFilename(),
                "application/pdf"
        );
    }

    private ResidentialComplex find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResidentialComplexNotFoundException(id));
    }
}
