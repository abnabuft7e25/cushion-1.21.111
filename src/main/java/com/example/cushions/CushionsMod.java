package com.example.cushions;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class CushionsMod implements ModInitializer {
    public static final String MOD_ID = "cushions";
    public static final String SEAT_TAG = "cushions_seat";
    public static final List<ArmorStandEntity> SEATS = new ArrayList<>();

    public static final String[] COLORS = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };

    @Override
    public void onInitialize() {
        List<Item> items = new ArrayList<>();

        for (String color : COLORS) {
            Identifier id = Identifier.of(MOD_ID, color + "_cushion");
            RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
            RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);

            Block block = Registry.register(Registries.BLOCK, blockKey,
                    new CushionBlock(AbstractBlock.Settings.copy(Blocks.WHITE_WOOL)
                            .registryKey(blockKey).nonOpaque()));
            Item item = Registry.register(Registries.ITEM, itemKey,
                    new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
            items.add(item);
        }

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COLORED_BLOCKS)
                .register(entries -> items.forEach(entries::add));

        // Remove the invisible seat when the player gets up
        ServerTickEvents.END_SERVER_TICK.register(server ->
                SEATS.removeIf(seat -> {
                    if (seat.isRemoved()) return true;
                    if (!seat.hasPassengers()) {
                        seat.discard();
                        return true;
                    }
                    return false;
                }));

        // Clean up leftover seats if the game was closed while sitting
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ArmorStandEntity stand
                    && stand.getCommandTags().contains(SEAT_TAG)
                    && !SEATS.contains(stand)) {
                stand.discard();
            }
        });
    }
}
