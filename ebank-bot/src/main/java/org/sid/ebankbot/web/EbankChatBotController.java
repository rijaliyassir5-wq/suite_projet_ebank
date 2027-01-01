package org.sid.ebankbot.web;

import org.sid.ebankbot.agents.EbankAiAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
public class EbankChatBotController {
    private final EbankAiAgent ebankAiAgent;

    public EbankChatBotController(EbankAiAgent ebankAiAgent) {
        this.ebankAiAgent = ebankAiAgent;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam(defaultValue = "Bonjour") String query,
                       @RequestParam(required = false) String conversationId) {
        return ebankAiAgent.chat(query, webConversation(conversationId));
    }

    @GetMapping(value = "/chat-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam(defaultValue = "Bonjour") String query,
                                   @RequestParam(required = false) String conversationId) {
        return ebankAiAgent.chatStream(query, webConversation(conversationId));
    }

    /** Prefixed so a web visitor cannot name a Discord or Telegram conversation. */
    private static String webConversation(String conversationId) {
        return "web-" + (conversationId == null || conversationId.isBlank() ? UUID.randomUUID() : conversationId);
    }
}
