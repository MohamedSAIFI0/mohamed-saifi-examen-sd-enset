package ma.saifi.beneficiaryservice.commande.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryDeletedEvent {
    private String id;
}
