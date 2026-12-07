package ma.saifi.transferservice.dto;

import ma.saifi.transferservice.enums.TransferStatus;

public record UpdateTransferStatusRequestDTO(
        TransferStatus statut
) {
}
