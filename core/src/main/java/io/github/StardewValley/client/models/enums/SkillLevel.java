package io.github.StardewValley.client.models.enums;

public enum SkillLevel {
    LEVEL_ZERO,
    LEVEL_ONE,
    LEVEL_TWO,
    LEVEL_THREE,
    LEVEL_FOUR;

    public int toInt() {
        return this.ordinal();
    }
}
