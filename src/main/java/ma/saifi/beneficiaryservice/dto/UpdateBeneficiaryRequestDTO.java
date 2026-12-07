package ma.saifi.beneficiaryservice.dto;

import ma.saifi.beneficiaryservice.enums.PersonType;

public record UpdateBeneficiaryRequestDTO(
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne
) {
}
