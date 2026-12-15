package org.sid.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import org.sid.ebankbot.agents.EbankAiAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
@ConditionalOnExpression("'${telegram.token:}' != ''")
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    @Value("${telegram.bot.username:EbankBot}")
    private String telegramBotUsername;

    private final EbankAiAgent aiAgent;

    public TelegramBot(EbankAiAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    @Override
    public String getBotUsername() {
        return telegramBotUsername;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement du bot Telegram", e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        String chatId = update.getMessage().getChatId().toString();
        String userMessage = update.getMessage().getText();
        try {
            execute(SendChatAction.builder().chatId(chatId).action("typing").build());
            String aiResponse = aiAgent.chat(userMessage, chatId);
            execute(SendMessage.builder().chatId(chatId).text(aiResponse == null ? "Je ne sais pas" : aiResponse).build());
        } catch (Exception e) {
            try {
                execute(SendMessage.builder()
                        .chatId(chatId)
                        .text("Désolé, une erreur est survenue lors du traitement de votre demande.")
                        .build());
            } catch (TelegramApiException ignored) {
                // ignore
            }
        }
    }
}
