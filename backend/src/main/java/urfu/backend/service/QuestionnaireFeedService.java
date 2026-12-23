package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.mapper.mapperQuestionnaireRequest;
import urfu.backend.repository.QuestionnaireRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('DEVELOPER')")
public class QuestionnaireFeedService {

    private final QuestionnaireRepository questionnaireRepository;
    private final mapperQuestionnaireRequest mapper;

    @Transactional(readOnly = true)
    public List<QuestionnaireResponse> listForDevelopers() {
        return questionnaireRepository.findAllByOrderByIdDesc().stream()
                .filter(q -> !Boolean.FALSE.equals(q.getActive()))
                .map(q -> mapper.toResponse(q, false))
                .toList();
    }
}
