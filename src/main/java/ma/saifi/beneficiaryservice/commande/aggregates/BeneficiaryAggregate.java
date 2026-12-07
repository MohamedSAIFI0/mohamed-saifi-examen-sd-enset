package ma.saifi.beneficiaryservice.commande.aggregates;

import lombok.extern.slf4j.Slf4j;
import ma.saifi.beneficiaryservice.commande.commandes.AddBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.DeleteBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.commandes.UpdateBeneficiaryCommand;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryCreatedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryDeletedEvent;
import ma.saifi.beneficiaryservice.commande.events.BeneficiaryUpdatedEvent;
import ma.saifi.beneficiaryservice.enums.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
    private boolean deleted;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(AddBeneficiaryCommand command) {
        log.info("AddBeneficiaryCommand recu : {}", command.getId());
        checkRules(command.getNom(), command.getPrenom(), command.getRib(), command.getTypePersonne());

        String cleanPrenom = command.getPrenom() != null ? command.getPrenom().trim() : null;
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom().trim(),
                cleanPrenom,
                command.getRib().replaceAll("\\s+", ""),
                command.getTypePersonne()
        ));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        log.info("UpdateBeneficiaryCommand recu : {}", command.getId());
        if (this.deleted) {
            throw new IllegalStateException("Beneficiaire deja supprime");
        }
        checkRules(command.getNom(), command.getPrenom(), command.getRib(), command.getTypePersonne());

        String cleanPrenom = command.getPrenom() != null ? command.getPrenom().trim() : null;
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                command.getId(),
                command.getNom().trim(),
                cleanPrenom,
                command.getRib().replaceAll("\\s+", ""),
                command.getTypePersonne()
        ));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        log.info("DeleteBeneficiaryCommand recu : {}", command.getId());
        if (this.deleted) {
            throw new IllegalStateException("Beneficiaire deja supprime");
        }
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
        this.deleted = false;
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        this.deleted = true;
    }

    private void checkRules(String nom, String prenom, String rib, PersonType typePersonne) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (typePersonne == null) {
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        }
        if (typePersonne == PersonType.PHYSIQUE && (prenom == null || prenom.isBlank())) {
            throw new IllegalArgumentException("Le prenom est obligatoire pour une personne physique");
        }
        if (!verifierRib(rib)) {
            throw new IllegalArgumentException("RIB invalide");
        }
    }

    private boolean verifierRib(String rib) {
        if (rib == null || rib.isBlank()) {
            return false;
        }
        String cleanRib = rib.replaceAll("\\s+", "");
        return cleanRib.matches("^\\d{24}$") && !cleanRib.matches("^0{24}$");
    }
}
