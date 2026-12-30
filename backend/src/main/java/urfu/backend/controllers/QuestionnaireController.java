package urfu.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import urfu.backend.DTO.QuestionnaireRequest;
import urfu.backend.DTO.QuestionnaireResponse;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.service.QuestionnaireFeedService;
import urfu.backend.service.QuestionnaireService;

import java.util.List;

@Tag(name = "Questionnaire-controller")
@RestController
@RequestMapping("/api/questionnaire")
@RequiredArgsConstructor
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final QuestionnaireFeedService questionnaireFeedService;

    @Operation(summary = "Создать анкету")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long create(@Valid @RequestBody QuestionnaireRequest request) {
        return questionnaireService.create(request);
    }

    @Operation(summary = "Лента активных анкет для застройщиков")
    @GetMapping
    public List<QuestionnaireResponse> listForDevelopers() {
        return questionnaireFeedService.listForDevelopers();
    }

    @Operation(summary = "Мои анкеты")
    @GetMapping("/my")
    public List<QuestionnaireResponse> listMy() {
        return questionnaireService.listMy();
    }

    @Operation(summary = "Получить свою анкету по ID")
    @GetMapping("/{id}")
    public QuestionnaireResponse getById(@PathVariable Long id) {
        return questionnaireService.getById(id);
    }

    @Operation(summary = "Подходящие ЖК по анкете")
    @GetMapping("/{id}/matches")
    public List<ResidentialComplexResponse> getMatches(@PathVariable Long id) {
        return questionnaireService.getMatchingComplexes(id);
    }

    @Operation(summary = "Обновить анкету")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long id, @Valid @RequestBody QuestionnaireRequest request) {
        questionnaireService.update(id, request);
    }

    @Operation(summary = "Удалить анкету")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        questionnaireService.delete(id);
    }
}
