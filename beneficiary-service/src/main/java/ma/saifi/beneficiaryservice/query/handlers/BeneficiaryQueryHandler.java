package ma.saifi.beneficiaryservice.query.handlers;

import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import ma.saifi.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.saifi.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.saifi.beneficiaryservice.query.queries.WatchBeneficiaryEventQuery;
import ma.saifi.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryQueryHandler(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @QueryHandler
    public List<Beneficiary> on(GetAllBeneficiariesQuery query) {
        return beneficiaryRepository.findAll();
    }

    @QueryHandler
    public Beneficiary on(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("BÃ©nÃ©ficiaire introuvable : " + query.getId()));
    }

    @QueryHandler
    public Beneficiary on(WatchBeneficiaryEventQuery query) {
        return beneficiaryRepository.findById(query.getId())
                .orElse(Beneficiary.builder().build());
    }
}
