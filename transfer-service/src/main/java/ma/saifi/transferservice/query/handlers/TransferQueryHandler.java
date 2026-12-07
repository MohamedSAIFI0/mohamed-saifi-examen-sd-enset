package ma.saifi.transferservice.query.handlers;

import ma.saifi.transferservice.query.entities.Transfer;
import ma.saifi.transferservice.query.queries.GetAllTransfersQuery;
import ma.saifi.transferservice.query.queries.GetTransferByIdQuery;
import ma.saifi.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.saifi.transferservice.query.queries.WatchTransferEventQuery;
import ma.saifi.transferservice.query.repository.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferQueryHandler {

    private final TransferRepository transferRepository;

    public TransferQueryHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @QueryHandler
    public List<Transfer> on(GetAllTransfersQuery query) {
        return transferRepository.findAll();
    }

    @QueryHandler
    public Transfer on(GetTransferByIdQuery query) {
        return transferRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByBeneficiaryQuery query) {
        return transferRepository.findByBeneficiaryId(query.getBeneficiaryId());
    }

    @QueryHandler
    public Transfer on(WatchTransferEventQuery query) {
        return transferRepository.findById(query.getId())
                .orElse(Transfer.builder().build());
    }
}
