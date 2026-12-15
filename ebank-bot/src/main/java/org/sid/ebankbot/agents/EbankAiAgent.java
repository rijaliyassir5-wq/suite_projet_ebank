package org.sid.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EbankAiAgent {
    private final ChatClient chatClient;

    public EbankAiAgent(ChatClient.Builder builder,
                        ChatMemory chatMemory,
                        ToolCallbackProvider tools) {
        this.chatClient = builder
                .defaultSystem("""
                        Vous êtes un assistant bancaire EBank.
                        Utilisez les tools MCP pour : clients, comptes, crédits (demande/approbation/rejet)
                        et analytics (dashboard, événements, stats crédits).
                        Si la question est hors sujet ou sans données, répondez "Je ne sais pas".
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(tools)
                .build();
    }

    public String chat(String query) {
        return chat(query, "C1");
    }

    public String chat(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    public String chat(Prompt prompt) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "C1"))
                .call()
                .content();
    }

    public Flux<String> chatStream(String query) {
        return chatStream(query, "C1");
    }

    public Flux<String> chatStream(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }

    public Flux<String> chatStream(Prompt prompt) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "C1"))
                .stream()
                .content();
    }
}
