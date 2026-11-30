# <img src="https://github.com/Zamatica/ItemRarity/blob/master/icon.png?raw=true" align="absmiddle"> ItemRarity

This plugin adds highlighting to show the "Rarity" of items based on the max between their Store, GE, or HA prices. Currently, there are 5 different rarity types: Common, Uncommon, Rare, Epic, and Legendary.

### ~ New ~
 - Right-click context menu options; while holding `Shift`
 - Added Ignore List, controlled through `Shift`+`RightClick` on an item
 - Added Overrides List, controlled through `Shift`+`RightClick` on an item
 - Display settings

![](https://i.imgur.com/JtrQDQk.png)

![](https://i.imgur.com/dTmXnsW.png)

## Configuration
### Price
The plugin supports checking which price you want to base the rarity color from.
When multiple prices are selected ItemRarity will use the max price between all selected.

![](https://i.imgur.com/i4PUBYI.png)

With these options selected the rarity is the max between the GE and HA prices of an item.

### Colors and Prices
All colors can be changed to fit personal tastes. The price an item value must be above to be a rarity can also be changed.

![](https://i.imgur.com/et8JkN5.png)

#### Overrides

Rarities can be manually overridden instead of using the item's price.
Items can be added to the override through the right-click context menu
while holding `Shift`. 

Format: `item name:Rarity,other:Rarity,Coins:Epic,Leather Boots:Legendary`
 - Comma separated `key:value` pairs

![](https://i.imgur.com/XGcOa7r.png)

### Display options

Various settings that control where rendering is enabled and what items to skip

#### Ignore List

Items in this list will be skipped when the plugin is rendering overlays.

Format: `item name,other,Coins,Leather Boots`
 - Comma Separated list

![](https://i.imgur.com/ePuFueO.png)
