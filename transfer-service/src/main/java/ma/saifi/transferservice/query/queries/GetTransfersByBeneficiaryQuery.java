package ma.saifi.transferservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetTransfersByBeneficiaryQuery {
    private String beneficiaryId;
}
