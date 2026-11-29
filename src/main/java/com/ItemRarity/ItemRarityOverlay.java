package com.ItemRarity;

// External
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

// Inventory/Items
import net.runelite.api.ItemComposition;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

// UI
import net.runelite.client.game.ItemManager;

// ItemRarityPlugin

import java.awt.*;
import java.awt.image.BufferedImage;


@Slf4j
public class ItemRarityOverlay extends WidgetItemOverlay
{
    private static final int INVENTORY_SIZE = 28;

    private final ItemRarityPlugin plugin;
    private final ItemRarityConfig config;
    private final ItemManager itemManager;

    @Inject
    private ItemRarityOverlay(ItemRarityPlugin plugin, ItemManager itemManager, ItemRarityConfig config)
    {
        this.plugin = plugin;
        this.config = config;
        this.itemManager = itemManager;

        showOnInterfaces(InterfaceID.EQUIPMENT);
        showOnEquipment();
        showOnInventory();
        showOnBank();
    }

    private long itemPrice(int itemId)
    {
        // Used to get High Alch Price
        ItemComposition itemDef = itemManager.getItemComposition(itemId);

        long maxPrice = 0;

        // Get GE price and High Alch Price
        final long gePrice = itemManager.getItemPrice(itemId);

        // High Alch Price
        final long haPrice = itemDef.getHaPrice();

        // Store Price of the item
        final long storePrice = itemDef.getPrice();

        if (plugin.getUseStoreValue())
        {
            maxPrice = Long.max(storePrice, maxPrice);
        }

        if (plugin.getUseGEValue())
        {
            maxPrice = Long.max(gePrice, maxPrice);
        }

        if (plugin.getUseHAValue())
        {
            maxPrice = Long.max(haPrice, maxPrice);
        }

        return maxPrice;
    }

    @Override
    public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem itemWidget)
    {
        final int location = WidgetUtil.componentToInterface(itemWidget.getWidget().getId());

        if (plugin.isIgnoredItem(itemId)) return;

        if (!config.getDisplayBank() && location == InterfaceID.BANKMAIN) return;
        if (!config.getDisplayEquipment() && location == InterfaceID.WORNITEMS) return;
        if (!config.getDisplayInventory() && location == InterfaceID.INVENTORY) return;


        long price = itemPrice(itemId);

        if (plugin.getUseStackCount())
        {
            price *= itemWidget.getQuantity();
        }

        // Get Rarity Color
        final Color color = plugin.getRarityColor(price);

        // Null check and alpha optimization
        if (color == null || color.getAlpha() == 0)
        {
            return;
        }

        Rectangle bounds = itemWidget.getCanvasBounds();

        final BufferedImage outline = itemManager.getItemOutline(itemId, itemWidget.getQuantity(), color);
        graphics.drawImage(outline, (int)bounds.getX(), (int)bounds.getY(), null);
    }
}
