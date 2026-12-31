package ru.snowgatherer;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class SnowGatherer implements ModInitializer {
    public static final String MOD_ID = "snowgatherer";
    public static final Identifier SNOW_SHOVEL_ID = Identifier.of(MOD_ID, "snow_shovel");
    public static final RegistryKey<Item> SNOW_SHOVEL_KEY =
            RegistryKey.of(RegistryKeys.ITEM, SNOW_SHOVEL_ID);
    public static final Item SNOW_SHOVEL = new SnowShovelItem(
            new Item.Settings().registryKey(SNOW_SHOVEL_KEY).maxDamage(200));

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, SNOW_SHOVEL_ID, SNOW_SHOVEL);
    }
}
