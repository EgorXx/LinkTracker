package backend.academy.linktracker.bot.statemachine.entity;

public enum StateType {
    TRACK_WAIT_URL_STATE,
    WAIT_CONFIRMATION_URL_TAGS_STATE,
    WAIT_URL_TAGS_STATE,
    UNTRACK_WAIT_URL_STATE,
    WAIT_CONFIRMATION_TAG_SEARCH_LINKS,
    WAIT_TAG_SEARCH_LINKS,
    CLEAR
}
