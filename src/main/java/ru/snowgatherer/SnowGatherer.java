package ru.snowgatherer;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class SnowGatherer implements ModInitializer {
    public static final String MOD_ID = "snowgatherer";
    public static final Item SNOW_SHOVEL = new SnowShovelItem(
            new Item.Settings().maxDamage(200));

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "snow_shovel"), SNOW_SHOVEL);
    }
}
