package backend.academy.linktracker.bot.dto;

import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import java.util.List;
import java.util.Map;

public record BotResponse(String answer, BotActionType action, Map<String, String> data, List<String> replyButtons) {}
