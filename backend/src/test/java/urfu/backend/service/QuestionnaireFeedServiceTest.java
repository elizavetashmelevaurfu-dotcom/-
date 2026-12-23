package urfu.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.mapper.mapperQuestionnaireRequest;
import urfu.backend.models.Questionnaire;
import urfu.backend.repository.QuestionnaireRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionnaireFeedServiceTest {

    @Mock
    private QuestionnaireRepository questionnaireRepository;

    private QuestionnaireFeedService service;

    @BeforeEach
    void setUp() {
        service = new QuestionnaireFeedService(questionnaireRepository, new mapperQuestionnaireRequest());
    }

    @Test
    void listForDevelopersSkipsInactiveAndHidesPrivateName() {
        Questionnaire publicQuestionnaire = questionnaire(1L, true, true, "Публичная");
        Questionnaire privateQuestionnaire = questionnaire(2L, null, false, "Скрытая");
        Questionnaire inactiveQuestionnaire = questionnaire(3L, false, true, "Неактивная");
        when(questionnaireRepository.findAllByOrderByIdDesc())
                .thenReturn(List.of(publicQuestionnaire, privateQuestionnaire, inactiveQuestionnaire));

        List<QuestionnaireResponse> result = service.listForDevelopers();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(QuestionnaireResponse::id).containsExactly(1L, 2L);
        assertThat(result).extracting(QuestionnaireResponse::name).containsExactly("Публичная", null);
        assertThat(result).allMatch(QuestionnaireResponse::active);
    }

    private static Questionnaire questionnaire(Long id, Boolean active, Boolean nameVisible, String name) {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(id);
        questionnaire.setActive(active);
        questionnaire.setNameVisible(nameVisible);
        questionnaire.setName(name);
        return questionnaire;
    }
}
