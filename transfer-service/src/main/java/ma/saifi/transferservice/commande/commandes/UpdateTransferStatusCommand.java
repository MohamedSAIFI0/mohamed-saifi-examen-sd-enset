package ma.saifi.transferservice.commande.commandes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.saifi.transferservice.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateTransferStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private TransferStatus statut;
}
