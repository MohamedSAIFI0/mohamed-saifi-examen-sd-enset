package ma.saifi.transferservice.dto;

import ma.saifi.transferservice.enums.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequestDTO(
        String beneficiaryId,
        String ribCompteDebite,
        BigDecimal montant,
        String description,
        TransferType type
) {
}
