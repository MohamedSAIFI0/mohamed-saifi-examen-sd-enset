package ma.saifi.beneficiaryservice.commande.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.saifi.beneficiaryservice.enums.PersonType;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryUpdatedEvent {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
}
