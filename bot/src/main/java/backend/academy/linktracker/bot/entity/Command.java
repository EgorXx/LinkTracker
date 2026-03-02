package backend.academy.linktracker.bot.entity;

public enum Command {
    START("/start", "старт"),
    HELP("/help", "помощь");

    private final String name;
    private final String description;

    Command(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static Command fromString(String text) {
        for (Command command : values()) {
            if (command.name.equalsIgnoreCase(text)) {
                return command;
            }
        }

        return null;
    }
}
