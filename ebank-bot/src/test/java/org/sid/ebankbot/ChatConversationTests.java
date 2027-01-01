package org.sid.ebankbot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.sid.ebankbot.agents.EbankAiAgent;
import org.sid.ebankbot.web.EbankChatBotController;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Chat memory is keyed by conversation, so visitors must never share an id. */
class ChatConversationTests {

    private EbankAiAgent agent;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        agent = mock(EbankAiAgent.class);
        mvc = MockMvcBuilders.standaloneSetup(new EbankChatBotController(agent)).build();
    }

    @Test
    void visitorsWithoutAConversationIdDoNotShareMemory() throws Exception {
        mvc.perform(get("/chat").param("query", "a"));
        mvc.perform(get("/chat").param("query", "b"));

        ArgumentCaptor<String> ids = ArgumentCaptor.forClass(String.class);
        verify(agent, times(2)).chat(org.mockito.ArgumentMatchers.anyString(), ids.capture());
        assertThat(ids.getAllValues()).doesNotHaveDuplicates();
    }

    /** Discord and Telegram use raw user ids: a web visitor must not be able to name one. */
    @Test
    void webConversationsAreSeparateFromDiscordAndTelegram() throws Exception {
        mvc.perform(get("/chat").param("query", "a").param("conversationId", "42"));
        mvc.perform(get("/chat-stream").param("query", "a").param("conversationId", "42"));

        verify(agent).chat(eq("a"), eq("web-42"));
        verify(agent).chatStream(eq("a"), eq("web-42"));
    }
}
