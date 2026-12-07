package net.elhaidyousef.chatbotservice.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 *
 * @author Yousef ELHAID
 */
@Service
public class EbankAIAgent {
    private static final String CONVERSATION_ID = "ebank";

    private final ChatClient chatClient;

    public EbankAIAgent(ChatClient.Builder builder, ChatMemory chatMemory, ToolCallbackProvider tools) {
        this.chatClient = builder
                .defaultSystem("""
                        Vous êtes un assistant bancaire qui répond aux questions des clients sur leurs bénéficiaires et leurs virements, en utilisant uniquement les outils fournis.
                        Vous ne pouvez pas créer, modifier ni supprimer de données.
                        Si l'information n'est pas disponible via les outils, répondez « Je ne sais pas ».
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(tools)
                .build();
    }

    public String askAgent(String query) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, CONVERSATION_ID))
                .call()
                .content();
    }

    public Flux<String> askAgentStream(String query) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, CONVERSATION_ID))
                .stream()
                .content();
    }
}
