package urfu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import urfu.backend.models.ResidentialComplex;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResidentialComplexRepository extends JpaRepository<ResidentialComplex, UUID> {

    List<ResidentialComplex> findByOwnerUsernameOrderByNameAsc(String username);
}
