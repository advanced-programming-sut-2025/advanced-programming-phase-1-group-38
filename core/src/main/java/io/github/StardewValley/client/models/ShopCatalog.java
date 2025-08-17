package io.github.StardewValley.client.models;

import io.github.StardewValley.client.models.enums.Shop.ShopEntry;

public final class ShopCatalog {
    public static java.util.List<ShopProduct> productsFor(Shop liveShop) {
        java.util.ArrayList<ShopProduct> out = new java.util.ArrayList<>();
        for (ShopEntry e : liveShop.getEntries()) {
            out.add(new ShopProduct(liveShop, e));
        }
        return out;
    }
}
