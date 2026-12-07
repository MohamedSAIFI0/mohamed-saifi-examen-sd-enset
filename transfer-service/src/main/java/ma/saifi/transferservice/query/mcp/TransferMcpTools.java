package ma.saifi.transferservice.query.mcp;

import ma.saifi.transferservice.query.entities.Transfer;
import ma.saifi.transferservice.query.queries.GetAllTransfersQuery;
import ma.saifi.transferservice.query.queries.GetTransferByIdQuery;
import ma.saifi.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "getAllTransfers", description = "Recupere la liste complete des virements bancaires")
    public List<Transfer> getAllTransfers() {
        return queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(Transfer.class)
        ).join();
    }

    @Tool(name = "getTransferById", description = "Recupere un virement a partir de son identifiant")
    public Transfer getTransferById(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
        ).join();
    }

    @Tool(name = "getTransfersByBeneficiary", description = "Recupere tous les virements associes a un beneficiaire donne")
    public List<Transfer> getTransfersByBeneficiary(@ToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(
                new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class)
        ).join();
    }
}
