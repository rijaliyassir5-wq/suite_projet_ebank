package org.sid.ebankbot.discord;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.sid.ebankbot.agents.EbankAiAgent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("'${discord.token:}' != ''")
public class DiscordBot extends ListenerAdapter {
    private final EbankAiAgent ebankAiAgent;

    public DiscordBot(EbankAiAgent ebankAiAgent) {
        this.ebankAiAgent = ebankAiAgent;
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) {
            return;
        }
        String query = event.getMessage().getContentRaw();
        String response = ebankAiAgent.chat(query, event.getAuthor().getId());
        if (response != null && response.length() > 1900) {
            response = response.substring(0, 1900) + "...";
        }
        event.getChannel().sendMessage(response == null ? "Je ne sais pas" : response).queue();
    }
}
