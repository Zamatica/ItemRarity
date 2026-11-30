package com.ItemRarity;

import com.google.common.collect.ImmutableSet;

public abstract class Rarity {
    public static final String Reset = "Reset";

    public static final String Common = "Common";

    public static final String Uncommon = "Uncommon";

    public static final String Rare = "Rare";

    public static final String Epic = "Epic";

    public static final String Legendary = "Legendary";

    public static final ImmutableSet<String> Rarities = ImmutableSet.of(
            Common,
            Uncommon,
            Rare,
            Epic,
            Legendary
    );
}
