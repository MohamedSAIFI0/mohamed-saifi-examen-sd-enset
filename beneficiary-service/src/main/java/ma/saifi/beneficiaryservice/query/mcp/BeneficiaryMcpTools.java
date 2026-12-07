package ma.saifi.beneficiaryservice.query.mcp;

import ma.saifi.beneficiaryservice.query.entities.Beneficiary;
import ma.saifi.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.saifi.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(name = "getAllBeneficiaries", description = "Recupere la liste complete des beneficiaires enregistres")
    public List<Beneficiary> getAllBeneficiaries() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)
        ).join();
    }

    @Tool(name = "getBeneficiaryById", description = "Recupere les informations d'un beneficiaire a partir de son identifiant")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "Identifiant du beneficiaire") String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}
