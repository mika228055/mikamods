package net.mika.example;

import net.mika.mikamods.registry.DeferredRegister;
import net.mika.mikamods.registry.RegistryObject;
import net.minecraft.block.Block;
import net.minecraft.block.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.mika.mikamods.api.ModInitializer;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.registry.Registry;

public class ExampleMod implements ModInitializer {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registry.BLOCK, "examplemod");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registry.ITEM, "examplemod");

    public static final RegistryObject<Block> EXAMPLE_BLOCK = BLOCKS.register("example_block",
            () -> new Block(Block.Settings.of(Material.STONE).strength(3.0f)));
    public static final RegistryObject<Item> EXAMPLE_ITEM = ITEMS.register("example_item",
            () -> new Item(new Item.Settings().group(ItemGroup.TOOLS)));
    public static final RegistryObject<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.register("example_block",
            () -> new BlockItem(EXAMPLE_BLOCK.get(), new Item.Settings().group(ItemGroup.TOOLS)));

    public ExampleMod() {
    }

    @Override
    public void onInitialize() {
        BLOCKS.register();
        ITEMS.register();
    }
}
