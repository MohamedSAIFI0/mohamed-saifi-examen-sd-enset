package ma.saifi.transferservice.commande.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.saifi.transferservice.enums.TransferStatus;
import ma.saifi.transferservice.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TransferCreatedEvent {
    private String id;
    private String beneficiaryId;
    private String ribCompteDebite;
    private BigDecimal montant;
    private String description;
    private Instant date;
    private TransferType type;
    private TransferStatus statut;
}
