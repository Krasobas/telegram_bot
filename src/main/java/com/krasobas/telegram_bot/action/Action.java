package com.krasobas.telegram_bot.action;

import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public interface Action {

    /**
     * Имя команды, по которому Action регистрируется в карте.
     * Например: "/start", "/new", "/help"
     */
    String commandName();

    /**
     * Описание команды для меню Telegram.
     * Пользователь увидит его рядом с командой при нажатии на кнопку «/».
     */
    String description();

    /**
     * Вызывается, когда пользователь выбирает команду
     * (например, нажимает кнопку или вводит "/start").
     */
    void handle(Message message, TelegramClient client);

    /**
     * Вызывается, когда пользователь вводит данные
     * в ответ на инструкцию бота.
     */
    void callback(Message message, TelegramClient client);
}
