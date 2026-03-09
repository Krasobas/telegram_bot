package com.krasobas.telegram_bot.action;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Slf4j
@Component
public class StartAction implements Action {

    @Override
    public String commandName() {
        return "/start";
    }

    @Override
    public String description() {
        return "Запуск";
    }

    @Override
    public void handle(Message message, TelegramClient client) {
        var text = """
                Добро пожаловать!
                """;
        try {
            client.execute(
                new SendMessage(message.getChatId().toString(), text)
            );
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки", e);
        }
    }

    @Override
    public void callback(Message message, TelegramClient client) {
        /* /start не ожидает пользовательского ввода */
    }
}
