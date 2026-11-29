package com.ItemRarity;

// External
import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

// RuneLite Plugins
import net.runelite.api.*;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

// RuneLite
import net.runelite.client.config.ConfigManager;

// UI
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

import java.awt.*;
import java.util.*;

@Slf4j
@PluginDescriptor(
	name = "ItemRarity"
)
public class ItemRarityPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ItemRarityConfig config;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ItemRarityOverlay overlay;

	private Set<String> ignoreItemList = new HashSet<String>();

	private final ImmutableSet<Integer> SUPPORTED_INTERFACES = ImmutableSet.of(
			InterfaceID.BANKMAIN,
			InterfaceID.BANKSIDE,
			InterfaceID.INVENTORY,
			InterfaceID.WORNITEMS,
			InterfaceID.EQUIPMENT
	);

	@Override
	protected void startUp() throws Exception
	{
		log.info("ItemRarity started!");
		overlayManager.add(overlay);

		ignoreItemList = new HashSet<>(Text.fromCSV(config.getIgnoredItems()));
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("ItemRarity stopped!");
		overlayManager.remove(overlay);
	}

	@Provides
	ItemRarityConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ItemRarityConfig.class);
	}

	ItemRarityConfig getConfig()
	{
		return config;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (event.getGroup().equals(ItemRarityConfig.GROUP))
			ignoreItemList = new HashSet<>(Text.fromCSV(config.getIgnoredItems()));
	}

	@Subscribe
	public void onMenuOpened(final MenuOpened event)
	{
		if (!client.isKeyPressed(KeyCode.KC_SHIFT))
		{
			return;
		}

		final MenuEntry first = event.getFirstEntry();
		final Widget widget = first.getWidget();

		if (widget == null) return;
		if (!SUPPORTED_INTERFACES.contains(WidgetUtil.componentToInterface(widget.getId()))) return;

		final String itemName = itemManager.getItemComposition(widget.getItemId()).getName();

		final String option = ignoreItemList.contains(itemName) ? "ItemRarity: Reset Item" : "ItemRarity: Ignore Item";

		// alt: find "Examine" (or some common menu entry item) and insert after that item
		client.getMenu().createMenuEntry(0)
				.setOption(option)
				.setTarget(first.getTarget())
				.setType(MenuAction.RUNELITE)
				.onClick(__ -> { updateIgnoreItemList(itemName); });
	}

	void updateIgnoreItemList(String itemName)
	{
		if (itemName == null)
		{
			log.warn("ItemRarity: Ignore item name is null!!");
			return;
		}
        log.debug("ItemRarity updateIgnoreItemList: {}", itemName);

		if (ignoreItemList.contains(itemName)) ignoreItemList.remove(itemName);
		else ignoreItemList.add(itemName);

		config.setIgnoreItems(Text.toCSV(ignoreItemList));
	}

	boolean isIgnoredItem(int itemId)
	{
		return ignoreItemList.contains(itemManager.getItemComposition(itemId).getName());
	}

	boolean getUseStoreValue()
	{
		return config.getUseStoreValue();
	}

	boolean getUseGEValue()
	{
		return config.getUseGEValue();
	}

	boolean getUseHAValue()
	{
		return config.getUseHAValue();
	}

	boolean getUseStackCount()
	{
		return config.getUseStackCount();
	}

	Color getRarityColor(final long itemPrice)
	{
		if (itemPrice < config.getCommonItemValue())
		{
			return config.getCommonItemColor();
		}
		else if (itemPrice < config.getUncommonItemValue())
		{
			return config.getUncommonItemColor();
		}
		else if (itemPrice < config.getRareItemValue())
		{
			return config.getRareItemColor();
		}
		else if (itemPrice < config.getEpicItemValue())
		{
			return config.getEpicItemColor();
		}

		return config.getLegendaryItemColor();
	}
}
