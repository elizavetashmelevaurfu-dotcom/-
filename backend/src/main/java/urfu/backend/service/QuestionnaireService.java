package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.InvalidFilterRangeException;
import urfu.backend.exciption.QuestionnaireNotFoundException;
import urfu.backend.mapper.mapperQuestionnaireRequest;
import urfu.backend.models.Questionnaire;
import urfu.backend.models.User;
import urfu.backend.repository.QuestionnaireRepository;
import urfu.backend.repository.UserRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class QuestionnaireService {

    private final QuestionnaireRepository questionnaireRepository;
    private final UserRepository userRepository;
    private final mapperQuestionnaireRequest mapper;
    private final ResidentialComplexMatchService complexMatchService;

    @Transactional
    public Long create(QuestionnaireRequest request) {
        validateRanges(request);

        Questionnaire entity = mapper.toEntity(request);
        entity.setUser(getCurrentUser());
        entity.setCreatedAt(Instant.now());

        return questionnaireRepository.save(entity).getId();
    }

    @Transactional(readOnly = true)
    public QuestionnaireResponse getById(Long id) {
        Questionnaire q = find(id);
        checkOwnership(q);
        return mapper.toResponse(q, true);
    }

    @Transactional(readOnly = true)
    public List<QuestionnaireResponse> listMy() {
        return questionnaireRepository.findByUserUsernameOrderByIdDesc(currentUsername()).stream()
                .map(q -> mapper.toResponse(q, true))
                .toList();
    }

    /** Подходящие покупателю ЖК по его анкете. */
    @Transactional(readOnly = true)
    public List<ResidentialComplexResponse> getMatchingComplexes(Long id) {
        Questionnaire questionnaire = find(id);
        checkOwnership(questionnaire);
        return complexMatchService.findMatches(questionnaire);
    }

    @Transactional
    public void update(Long id, QuestionnaireRequest request) {
        validateRanges(request);

        Questionnaire entity = find(id);
        checkOwnership(entity);

        mapper.updateEntity(entity, request);
    }

    @Transactional
    public void delete(Long id) {
        Questionnaire entity = find(id);
        checkOwnership(entity);
        questionnaireRepository.delete(entity);
    }

    private Questionnaire find(Long id) {
        return questionnaireRepository.findById(id)
                .orElseThrow(() -> new QuestionnaireNotFoundException(id));
    }

    private void validateRanges(QuestionnaireRequest request) {
        if (request.minArea() > request.maxArea()) {
            throw new InvalidFilterRangeException("Минимальная площадь не может быть больше максимальной");
        }
        if (request.minFloor() > request.maxFloor()) {
            throw new InvalidFilterRangeException("Минимальный этаж не может быть больше максимального");
        }
        if (request.minCompletionYear() > request.maxCompletionYear()) {
            throw new InvalidFilterRangeException("Год начала сдачи не может быть больше года окончания");
        }
    }

    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private User getCurrentUser() {
        return userRepository.findByUsername(currentUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in DB"));
    }

    private void checkOwnership(Questionnaire questionnaire) {
        if (questionnaire.getUser() == null || !questionnaire.getUser().getUsername().equals(currentUsername())) {
            throw new AccessDeniedException("You do not have permission to access this questionnaire");
        }
    }
}
