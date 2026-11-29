package urfu.backend.exciption;

public class QuestionnaireNotFoundException extends BusinessException {
    public QuestionnaireNotFoundException(Long id) {
        super("Анкета не найдена: id=" + id, "QUESTIONNAIRE_NOT_FOUND");
    }
}
