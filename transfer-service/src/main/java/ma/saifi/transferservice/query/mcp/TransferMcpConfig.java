package ma.saifi.transferservice.query.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransferMcpConfig {

    @Bean
    public ToolCallbackProvider transferTools(TransferMcpTools transferMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(transferMcpTools)
                .build();
    }
}
