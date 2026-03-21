package backend.academy.linktracker.bot.entity;

import lombok.Getter;

@Getter
public enum MessageKey {
    COMMAND_START("command.start"),
    COMMAND_UNKNOWN("command.unknown"),
    COMMAND_TRACK_START("command.track.start"),
    COMMAND_WRONG_URL_FORMAT("command.wrong.format.url"),
    COMMAND_TRACK_SUGGESTION_TAGS("command.track.suggestion.tags"),
    COMMAND_TRACK_INPUT_TAGS("command.track.input.tags"),
    COMMAND_TRACK_WRONG_INPUT_TAGS_FORMAT("command.track.wrong.format.input.tags"),
    COMMAND_WRONG_SUGGESTION_TAGS_FORMAT("command.wrong.format.suggestion.tags"),
    COMMAND_TRACK_END("command.track.end"),
    COMMAND_UNTRACK_END("command.untrack.end"),
    COMMAND_LIST_INPUT_TAG("command.list.input.tag"),
    COMMAND_LIST_WRONG_FORMAT_INPUT_TAG("command.list.wrong.format.input.tag"),
    COMMAND_LIST_END("command.list.end"),
    COMMAND_CANCEL("command.cancel"),
    COMMAND_LIST_START("command.list.start"),
    COMMAND_UNTRACK_START("command.untrack.start"),
    CHAT_ALREADY_REGISTER("chat.alreadyregister"),
    CHAT_NOT_FOUND("chat.notfound"),
    LINK_NOT_FOUND("link.notfound"),
    LINK_ALREADY_TRACK("link.alreadytrack"),
    SOMETHING_WRONG("something.wrong"),
    LINK_SUCCESSFUL_SAVE_WITH_TAG("link.successfull.save.with.tag"),
    LINK_SUCCESSFUL_SAVE_WITHOUT_TAG("link.successfull.save.without.tag"),
    LINK_SUCCESSFUL_DELETE_WITH_TAG("link.successfull.delete.with.tag"),
    LINK_SUCCESSFUL_DELETE_WITHOUT_TAG("link.successfull.delete.without.tag");

    private String key;

    MessageKey(String key) {
        this.key = key;
    }
}
