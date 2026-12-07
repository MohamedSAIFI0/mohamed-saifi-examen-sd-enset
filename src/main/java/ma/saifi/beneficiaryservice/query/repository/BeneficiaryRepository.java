package ma.saifi.beneficiaryservice.query.repository;

import ma.saifi.beneficiaryservice.enums.PersonType;
import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    Optional<Beneficiary> findByRib(String rib);
    List<Beneficiary> findByTypePersonne(PersonType typePersonne);
}
