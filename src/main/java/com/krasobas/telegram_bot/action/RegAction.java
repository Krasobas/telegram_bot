package com.krasobas.telegram_bot.action;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Slf4j
@Component
public class RegAction implements Action {

    @Override
    public String commandName() {
        return "/new";
    }

    @Override
    public String description() {
        return "Регистрация";
    }

    @Override
    public void handle(Message message, TelegramClient client) {
        send(client, message.getChatId(),
            "Введите почту для регистрации:");
    }

    @Override
    public void callback(Message message, TelegramClient client) {
        var email = message.getText();
        send(client, message.getChatId(),
            "Пользователь успешно зарегистрирован с почтой: " + email);
    }

    private void send(TelegramClient client, Long chatId, String text) {
        try {
            client.execute(new SendMessage(chatId.toString(), text));
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки", e);
        }
    }
}
