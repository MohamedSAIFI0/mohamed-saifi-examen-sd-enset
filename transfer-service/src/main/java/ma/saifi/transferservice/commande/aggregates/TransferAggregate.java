package ma.saifi.transferservice.commande.aggregates;

import lombok.extern.slf4j.Slf4j;
import ma.saifi.transferservice.commande.commandes.CreateTransferCommand;
import ma.saifi.transferservice.commande.commandes.UpdateTransferStatusCommand;
import ma.saifi.transferservice.commande.events.TransferCreatedEvent;
import ma.saifi.transferservice.commande.events.TransferStatusUpdatedEvent;
import ma.saifi.transferservice.enums.TransferStatus;
import ma.saifi.transferservice.enums.TransferType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;

@Aggregate
@Slf4j
public class TransferAggregate {

    private static final BigDecimal MONTANT_MIN = BigDecimal.valueOf(100);
    private static final BigDecimal SOLDE_SIMULE = BigDecimal.valueOf(50000);

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String ribCompteDebite;
    private BigDecimal montant;
    private String description;
    private Instant date;
    private TransferType type;
    private TransferStatus statut;

    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        log.info("CreateTransferCommand recu : {}", command.getId());
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("L'identifiant du beneficiaire est obligatoire");
        }
        if (command.getRibCompteDebite() == null || !command.getRibCompteDebite().replaceAll("\\s+", "").matches("^\\d{24}$")) {
            throw new IllegalArgumentException("Le RIB du compte debite est invalide");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de virement est obligatoire");
        }
        if (command.getMontant() == null || command.getMontant().compareTo(MONTANT_MIN) <= 0) {
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a 100 DH");
        }
        String cleanRib = command.getRibCompteDebite().replaceAll("\\s+", "");
        if (!verifierSoldeSuffisant(cleanRib, command.getMontant())) {
            throw new IllegalArgumentException("Le solde du compte source est insuffisant");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(),
                command.getBeneficiaryId().trim(),
                cleanRib,
                command.getMontant(),
                command.getDescription(),
                Instant.now(),
                command.getType(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        log.info("UpdateTransferStatusCommand recu : {} -> {}", command.getId(), command.getStatut());
        if (!isTransitionAutorisee(this.statut, command.getStatut())) {
            throw new IllegalStateException("Transition non autorisee de " + this.statut + " vers " + command.getStatut());
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(command.getId(), command.getStatut()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.ribCompteDebite = event.getRibCompteDebite();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.statut = event.getStatut();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.statut = event.getStatut();
    }

    private boolean verifierSoldeSuffisant(String ribCompteDebite, BigDecimal montant) {
        BigDecimal solde = ribCompteDebite.endsWith("0000") ? BigDecimal.ZERO : SOLDE_SIMULE;
        return solde.compareTo(montant) >= 0;
    }

    private boolean isTransitionAutorisee(TransferStatus current, TransferStatus target) {
        if (target == null || current == target) {
            return false;
        }
        return current == TransferStatus.PENDING
                && (target == TransferStatus.EXECUTED
                || target == TransferStatus.REJECTED
                || target == TransferStatus.CANCELED);
    }
}
