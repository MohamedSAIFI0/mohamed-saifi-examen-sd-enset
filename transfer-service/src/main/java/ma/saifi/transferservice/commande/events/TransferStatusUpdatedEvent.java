package ma.saifi.transferservice.commande.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.saifi.transferservice.enums.TransferStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TransferStatusUpdatedEvent {
    private String id;
    private TransferStatus statut;
}
