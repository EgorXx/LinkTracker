package backend.academy.linktracker.bot.util;

import backend.academy.linktracker.bot.entity.Command;
import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageUtil {
    public String getMessageHelpCommand() {
        StringBuilder sb = new StringBuilder();
        sb.append("Список доступных команд:\n");

        for (Command command : Command.values()) {
            sb.append("\t- ");
            sb.append(command.getName());
            sb.append("\n");
        }

        return sb.toString();
    }

    public String getMessageStartCommand() {
        return """
            Добро пожаловать!
            Используйте команду /help, чтобы посмотреть доступные команды
            """;
    }

    public String getMessageUnknownCommand() {
        return """
            Неизваестная команда.
            Воспользуйтесь командой /help, чтобы посмотреть доступные команды.
            """;
    }
}
