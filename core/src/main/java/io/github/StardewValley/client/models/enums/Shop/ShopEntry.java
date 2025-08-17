package io.github.StardewValley.client.models.enums.Shop;

import io.github.StardewValley.client.models.ItemType;

public interface ShopEntry {
    String getDisplayName();
    String getDescription();
    int getPrice();
    int getDailyLimit();
    ItemType getItemType();
}
