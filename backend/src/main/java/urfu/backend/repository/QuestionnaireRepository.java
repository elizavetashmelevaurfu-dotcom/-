package urfu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import urfu.backend.models.Questionnaire;

import java.util.List;

public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {

    List<Questionnaire> findByUserUsernameOrderByIdDesc(String username);

    List<Questionnaire> findAllByOrderByIdDesc();
}
