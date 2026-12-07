package ma.saifi.transferservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.saifi.transferservice.commande.events.TransferCreatedEvent;
import ma.saifi.transferservice.commande.events.TransferStatusUpdatedEvent;
import ma.saifi.transferservice.query.entities.Transfer;
import ma.saifi.transferservice.query.queries.WatchTransferEventQuery;
import ma.saifi.transferservice.query.repository.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TransferEventHandler {

    private final TransferRepository transferRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public TransferEventHandler(TransferRepository transferRepository, QueryUpdateEmitter queryUpdateEmitter) {
        this.transferRepository = transferRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("TransferCreatedEvent recu : {}", event.getId());
        Transfer transfer = Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .ribCompteDebite(event.getRibCompteDebite())
                .montant(event.getMontant())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .statut(event.getStatut())
                .build();
        Transfer saved = transferRepository.save(transfer);
        queryUpdateEmitter.emit(
                WatchTransferEventQuery.class,
                query -> query.getId() == null || query.getId().equals(event.getId()),
                saved
        );
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        log.info("TransferStatusUpdatedEvent recu : {} -> {}", event.getId(), event.getStatut());
        transferRepository.findById(event.getId()).ifPresent(transfer -> {
            transfer.setStatut(event.getStatut());
            Transfer saved = transferRepository.save(transfer);
            queryUpdateEmitter.emit(
                    WatchTransferEventQuery.class,
                    query -> query.getId() == null || query.getId().equals(event.getId()),
                    saved
            );
        });
    }
}
