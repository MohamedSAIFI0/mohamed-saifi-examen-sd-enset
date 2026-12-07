package ma.saifi.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class BankAssistantAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire qui repond en francais de maniere claire et concise.
            Utilise les outils MCP disponibles pour consulter les beneficiaires et les virements.
            Ne fabrique jamais de donnees : si aucune donnee n'est trouvee, indique-le simplement.
            """;

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    public BankAssistantAgent(ChatClient.Builder builder, ObjectProvider<ToolCallbackProvider> provider) {
        this.toolCallbackProvider = provider.getIfAvailable();
        ChatClient.Builder configured = builder.defaultSystem(SYSTEM_PROMPT);
        if (this.toolCallbackProvider != null) {
            configured.defaultToolCallbacks(this.toolCallbackProvider);
        }
        this.chatClient = configured.build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public List<String> listTools() {
        if (toolCallbackProvider == null) {
            return List.of();
        }
        return Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .map(ToolCallback::getToolDefinition)
                .map(def -> def.name() + " : " + def.description())
                .toList();
    }
}
