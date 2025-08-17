package io.github.StardewValley.client.models.enums.Commands;

import java.util.regex.Matcher;

public interface Command {
    String getPattern();
    Matcher getMatcher(String input);
}
