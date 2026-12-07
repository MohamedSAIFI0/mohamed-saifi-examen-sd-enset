package ma.saifi.transferservice.query.repository;

import ma.saifi.transferservice.enums.TransferStatus;
import ma.saifi.transferservice.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);
    List<Transfer> findByStatut(TransferStatus statut);
}
