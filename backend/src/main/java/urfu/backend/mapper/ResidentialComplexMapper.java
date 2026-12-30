package urfu.backend.mapper;

import org.springframework.stereotype.Component;
import urfu.backend.DTO.ResidentialComplexRequest;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.models.ResidentialComplex;

import java.util.ArrayList;
import java.util.List;

@Component
public class ResidentialComplexMapper {

    public ResidentialComplex toEntity(ResidentialComplexRequest request) {
        ResidentialComplex entity = new ResidentialComplex();
        updateEntity(entity, request);
        return entity;
    }

    public void updateEntity(ResidentialComplex entity, ResidentialComplexRequest request) {
        entity.setName(request.name());
        entity.setCity(request.city());

        entity.setMinArea(request.minArea());
        entity.setMaxArea(request.maxArea());
        entity.setFloor(request.floor());
        entity.setCompletionYear(request.completionYear());
        entity.setCompletionQuarter(request.completionQuarter());
        entity.setMinPrice(request.minPrice());
        entity.setMaxPrice(request.maxPrice());

        replace(entity.getMetroStations(), request.metroStations());
        replace(entity.getDistricts(), request.districts());
        replace(entity.getApartmentTypes(), request.apartmentTypes());
        replace(entity.getEuroFormats(), request.euroFormats());
        replace(entity.getRenovationTypes(), request.renovationTypes());
        replace(entity.getFinancialInstruments(), request.financialInstruments());

        if (request.removeRender()) {
            entity.setRenderPhoto(null);
            entity.setRenderPhotoFilename(null);
            entity.setRenderPhotoContentType(null);
        }
        if (request.removePresentation()) {
            entity.setPresentationPdf(null);
            entity.setPresentationFilename(null);
        }
    }

    public ResidentialComplexResponse toResponse(ResidentialComplex e) {
        return new ResidentialComplexResponse(
                e.getId(),
                e.getName(),
                e.getCity(),
                new ArrayList<>(e.getMetroStations()),
                new ArrayList<>(e.getDistricts()),
                new ArrayList<>(e.getApartmentTypes()),
                new ArrayList<>(e.getEuroFormats()),
                e.getMinArea(),
                e.getMaxArea(),
                e.getFloor(),
                new ArrayList<>(e.getRenovationTypes()),
                new ArrayList<>(e.getFinancialInstruments()),
                e.getCompletionYear(),
                e.getCompletionQuarter(),
                e.getMinPrice(),
                e.getMaxPrice(),
                e.getRenderPhotoFilename() != null,
                e.getPresentationFilename() != null,
                e.getRenderPhotoFilename(),
                e.getPresentationFilename()
        );
    }

    private static void replace(List<String> target, List<String> source) {
        target.clear();
        if (source != null) target.addAll(source);
    }
}
