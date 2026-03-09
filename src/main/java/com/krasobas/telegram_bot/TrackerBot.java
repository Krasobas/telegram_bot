package com.krasobas.telegram_bot;

import com.krasobas.telegram_bot.action.Action;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.BotSession;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.AfterBotRegistration;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TrackerBot implements SpringLongPollingBot,
    LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;
    private final String token;

    /**
     * Карта: текст команды → Action.
     * Заполняется автоматически из всех бинов Action в контексте Spring.
     */
    private final Map<String, Action> actions;

    /**
     * Карта: chatId → Action, который ожидает ввода от пользователя.
     * ConcurrentHashMap, т.к. бот может обрабатывать сообщения
     * от разных пользователей.
     */
    private final Map<Long, Action> bindingBy = new ConcurrentHashMap<>();

    public TrackerBot(@Value("${telegram.bot.token}") String token,
                      List<Action> actionBeans) {
        this.token = token;
        this.telegramClient = new OkHttpTelegramClient(token);
        this.actions = actionBeans.stream()
            .collect(Collectors.toMap(
                Action::commandName,
                Function.identity()
            ));
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        var message = update.getMessage();
        var chatId = message.getChatId();
        var text = message.getText();

        var action = actions.get(text);
        if (action != null) {
            /* Пришла известная команда */
            action.handle(message, telegramClient);
            bindingBy.put(chatId, action);
        } else if (bindingBy.containsKey(chatId)) {
            /* Пришёл текст, и у пользователя есть незавершённое действие */
            var bound = bindingBy.remove(chatId);
            bound.callback(message, telegramClient);
        } else {
            /* Неизвестная команда */
            sendText(chatId, "Неизвестная команда. Используйте /start.");
        }
    }

    private void sendText(Long chatId, String text) {
        try {
            telegramClient.execute(
                new SendMessage(chatId.toString(), text)
            );
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки сообщения в чат {}", chatId, e);
        }
    }

    /**
     * Устанавливает меню команд в Telegram.
     * Вызывается один раз после успешной регистрации бота.
     */
    @AfterBotRegistration
    public void afterRegistration(BotSession botSession) {
        try {
            var commands = actions.values().stream()
                .map(a -> new BotCommand(a.commandName(), a.description()))
                .toList();
            telegramClient.execute(new SetMyCommands(
                commands, new BotCommandScopeDefault(), null
            ));
            log.info("Команды меню установлены: {}", commands.size());
        } catch (TelegramApiException e) {
            log.error("Ошибка установки команд меню", e);
        }
    }
}