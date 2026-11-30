package com.ItemRarity;

// External
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;

import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

// RuneLite Plugins
import net.runelite.api.*;
import net.runelite.api.Menu;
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
import net.runelite.client.util.ColorUtil;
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

	private Map<String, String> overrides = new HashMap<>();
	private final Splitter.MapSplitter overrideSplitter = Splitter.on(',')
					.omitEmptyStrings()
					.trimResults()
					.withKeyValueSeparator(':');
	private final Joiner.MapJoiner overrideJoiner = Joiner.on(',').withKeyValueSeparator(':');

	private final Map<String, Color> rarityColors = new HashMap<>();

	private final ImmutableSet<Integer> SUPPORTED_INTERFACES = ImmutableSet.of(
			InterfaceID.BANKMAIN,
			InterfaceID.BANKSIDE,
			InterfaceID.INVENTORY,
			InterfaceID.WORNITEMS,
			InterfaceID.EQUIPMENT
	);

	@Override
	protected void startUp()
	{
		log.info("ItemRarity started!");
		overlayManager.add(overlay);

		reloadConfig();
	}

	@Override
	protected void shutDown()
	{
		log.info("ItemRarity stopped!");
		overlayManager.remove(overlay);
	}

	@Provides
	ItemRarityConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ItemRarityConfig.class);
	}

	private void reloadConfig()
	{
		ignoreItemList = new HashSet<>(Text.fromCSV(config.getIgnoredItems()));

		try {
			// MapSplitters return immutable maps :(
			overrides = new HashMap<>(overrideSplitter.split(config.getRarityOverrides()));
			log.debug("Overrides: {}", overrides);
		} catch (Exception e) {
			log.error("Error loading overrides!", e);
		}

		rarityColors.put(Rarity.Common, config.getCommonItemColor());
		rarityColors.put(Rarity.Uncommon, config.getUncommonItemColor());
		rarityColors.put(Rarity.Rare, config.getRareItemColor());
		rarityColors.put(Rarity.Epic, config.getEpicItemColor());
		rarityColors.put(Rarity.Legendary, config.getLegendaryItemColor());
	}

	// ---- RuneLite Events ---- //

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!event.getGroup().equals(ItemRarityConfig.GROUP)) return;

		reloadConfig();
	}

	@Subscribe
	public void onMenuOpened(final MenuOpened event)
	{
		if (!client.isKeyPressed(KeyCode.KC_SHIFT)) return;

		final MenuEntry first = event.getFirstEntry();
		final Widget widget = first.getWidget();

		if (widget == null) return;
		if (!SUPPORTED_INTERFACES.contains(WidgetUtil.componentToInterface(widget.getId()))) return;

		final String itemName = itemManager.getItemComposition(widget.getItemId()).getName();

		final String option = ignoreItemList.contains(itemName) ? "ItemRarity: Render Item" : "ItemRarity: Ignore Item";

		final MenuEntry[] entries = event.getMenuEntries();

		// find "Examine" (or some common menu entry item) and insert after that item
		// using just `0` seemed to make the two top level menu entries render in different places
		int i = entries.length - 1;
		for (; i > 0; i--) if ("Examine".equals(entries[i].getOption())) break;

		client.getMenu().createMenuEntry(i)
				.setOption(option)
				.setType(MenuAction.RUNELITE)
				.onClick(__ -> updateIgnoreItemList(itemName));

		final Menu overrides = client.getMenu().createMenuEntry(i)
				.setOption("ItemRarity: Overrides")
				.setType(MenuAction.RUNELITE)
				.createSubMenu();

		overrides.createMenuEntry(0)
				.setOption(Rarity.Reset)
				.setTarget(first.getTarget())
				.setType(MenuAction.RUNELITE)
				.onClick(__ -> updateOverride(itemName, Rarity.Reset));

		Rarity.Rarities.forEach(
				itemRarity -> overrides.createMenuEntry(0)
					.setOption(ColorUtil.prependColorTag(itemRarity, rarityColors.getOrDefault(itemRarity, Color.PINK)))
					.setType(MenuAction.RUNELITE)
					.onClick(__ -> updateOverride(itemName, itemRarity))
		);
	}

	// ---- Rarity ---- //

	private void updateOverride(final String itemName, final String rarity) {
        log.debug("Updating override for item: {} rarity: {}", itemName, rarity);

		if (Rarity.Reset.equals(rarity)) overrides.remove(itemName);
		else overrides.put(itemName, rarity);

		config.setRarityOverrides(overrideJoiner.join(overrides));
	}

	// ---- Ignore List ---- //

	private void updateIgnoreItemList(String itemName)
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

	// ---- Pricing ---- //

	@Nullable
	Color getRarityColor(final int itemId, final int quantity)
	{
		final String name = itemManager.getItemComposition(itemId).getName();

		long itemPrice = getItemPrice(itemId);
		if (config.getUseStackCount()) itemPrice *= quantity;

		if (overrides.containsKey(name)) return rarityColors.get(overrides.get(name));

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

	private long getItemPrice(int itemId)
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

		if (config.getUseStoreValue())
		{
			maxPrice = Long.max(storePrice, maxPrice);
		}

		if (config.getUseGEValue())
		{
			maxPrice = Long.max(gePrice, maxPrice);
		}

		if (config.getUseHAValue())
		{
			maxPrice = Long.max(haPrice, maxPrice);
		}

		return maxPrice;
	}
}
