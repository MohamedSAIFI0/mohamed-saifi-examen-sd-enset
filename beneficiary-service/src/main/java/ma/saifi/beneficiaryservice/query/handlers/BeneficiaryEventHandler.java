package ma.saifi.beneficiaryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryCreatedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryDeletedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryUpdatedEvent;
import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import ma.saifi.beneficiaryservice.query.queries.WatchBeneficiaryEventQuery;
import ma.saifi.beneficiaryservice.query.repository.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository beneficiaryRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public BeneficiaryEventHandler(BeneficiaryRepository beneficiaryRepository, QueryUpdateEmitter queryUpdateEmitter) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event, EventMessage<BeneficiaryCreatedEvent> eventMessage) {
        log.info("BeneficiaryCreatedEvent recu : {}", event.getId());
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .typePersonne(event.getTypePersonne())
                .createdAt(eventMessage.getTimestamp())
                .build();
        Beneficiary saved = beneficiaryRepository.save(beneficiary);
        queryUpdateEmitter.emit(
                WatchBeneficiaryEventQuery.class,
                query -> query.getId() == null || query.getId().equals(event.getId()),
                saved
        );
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        log.info("BeneficiaryUpdatedEvent recu : {}", event.getId());
        beneficiaryRepository.findById(event.getId()).ifPresent(beneficiary -> {
            beneficiary.setNom(event.getNom());
            beneficiary.setPrenom(event.getPrenom());
            beneficiary.setRib(event.getRib());
            beneficiary.setTypePersonne(event.getTypePersonne());
            Beneficiary saved = beneficiaryRepository.save(beneficiary);
            queryUpdateEmitter.emit(
                    WatchBeneficiaryEventQuery.class,
                    query -> query.getId() == null || query.getId().equals(event.getId()),
                    saved
            );
        });
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        log.info("BeneficiaryDeletedEvent recu : {}", event.getId());
        beneficiaryRepository.deleteById(event.getId());
    }
}
