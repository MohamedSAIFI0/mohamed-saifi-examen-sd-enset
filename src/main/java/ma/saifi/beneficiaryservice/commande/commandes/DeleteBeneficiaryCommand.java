package ma.saifi.beneficiaryservice.commande.commandes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class DeleteBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String id;
}
