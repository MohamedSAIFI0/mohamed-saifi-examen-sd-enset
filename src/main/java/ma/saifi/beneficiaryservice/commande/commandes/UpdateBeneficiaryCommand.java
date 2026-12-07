package ma.saifi.beneficiaryservice.commande.commandes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.saifi.beneficiaryservice.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
}
