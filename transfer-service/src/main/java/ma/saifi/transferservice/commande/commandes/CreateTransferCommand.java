package ma.saifi.transferservice.commande.commandes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.saifi.transferservice.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class CreateTransferCommand {
    @TargetAggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String ribCompteDebite;
    private BigDecimal montant;
    private String description;
    private TransferType type;
}
