package net.mika.mikamods.registry;

import net.mika.mikamods.util.LoggerUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.registry.Registry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class RegistryManager {
    private static final List<DeferredRegister<?>> REGISTERS = new ArrayList<>();
    private static boolean frozen;

    static void add(DeferredRegister<?> register) {
        if (frozen) throw new IllegalStateException("Registries are already frozen");
        REGISTERS.add(register);
    }

    static boolean isFrozen() {
        return frozen;
    }

    /** Called once, at the end of Bootstrap.initialize(). */
    public static void fire() {
        if (frozen) return;

        // Blocks first (BlockItems need them), then items, then the rest. The sort is stable.
        REGISTERS.sort(Comparator.comparingInt((DeferredRegister<?> r) -> order(r.registry())));
        REGISTERS.forEach(DeferredRegister::apply);
        frozen = true;

        syncBlockStates();
        syncBlockItems();
    }

    private static int order(Registry<?> registry) {
        if (registry == Registry.BLOCK) return 0;
        if (registry == Registry.ITEM) return 1;
        return 2;
    }

    // Chunk packets send block states as numbers from Block.STATE_IDS. Vanilla fills it
    // before mods register, so without this a modded state is sent as 0 (air).
    private static void syncBlockStates() {
        int added = 0;
        for (Block block : Registry.BLOCK) {
            for (BlockState state : block.getStateManager().getStates()) {
                if (Block.STATE_IDS.getRawId(state) == -1) {
                    Block.STATE_IDS.add(state);
                    state.initShapeCache();
                    added++;
                }
            }
        }
        LoggerUtil.info("Added " + added + " modded block states");
    }

    // Lets block.asItem(), pick block and drops find the BlockItem.
    private static void syncBlockItems() {
        for (Item item : Registry.ITEM) {
            if (item instanceof BlockItem && !Item.BLOCK_ITEMS.containsValue(item)) {
                ((BlockItem) item).appendBlocks(Item.BLOCK_ITEMS, item);
            }
        }
    }
}
