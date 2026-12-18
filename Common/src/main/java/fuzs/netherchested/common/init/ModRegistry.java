package fuzs.netherchested.common.init;

import fuzs.netherchested.common.NetherChested;
import fuzs.netherchested.common.world.inventory.NetherChestMenu;
import fuzs.netherchested.common.world.item.component.LimitlessItemContainerContents;
import fuzs.netherchested.common.world.level.block.NetherChestBlock;
import fuzs.netherchested.common.world.level.block.entity.NetherChestBlockEntity;
import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Collections;

public class ModRegistry {
    static final RegistryManager REGISTRIES = RegistryManager.from(NetherChested.MOD_ID);
    /**
     * @see net.minecraft.core.component.DataComponents#CONTAINER
     */
    public static final Holder.Reference<DataComponentType<LimitlessItemContainerContents>> UNLIMITED_CONTAINER_DATA_COMPONENT_TYPE = REGISTRIES.registerDataComponentType(
            "unlimited_container",
            (DataComponentType.Builder<LimitlessItemContainerContents> builder) -> {
                return builder.persistent(LimitlessItemContainerContents.CODEC)
                        .networkSynchronized(LimitlessItemContainerContents.STREAM_CODEC)
                        .cacheEncoding();
            });
    public static final Holder.Reference<Block> NETHER_CHEST_BLOCK = REGISTRIES.registerBlock("nether_chest",
            NetherChestBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.ENDER_CHEST));
    public static final Holder.Reference<Item> NETHER_CHEST_ITEM = REGISTRIES.registerBlockItem(NETHER_CHEST_BLOCK);
    public static final Holder.Reference<BlockEntityType<NetherChestBlockEntity>> NETHER_CHEST_BLOCK_ENTITY_TYPE = REGISTRIES.registerBlockEntityType(
            "nether_chest",
            NetherChestBlockEntity::new,
            () -> Collections.singleton(NETHER_CHEST_BLOCK.value()));
    public static final Holder.Reference<MenuType<NetherChestMenu>> NETHER_CHEST_MENU_TYPE = REGISTRIES.registerMenuType(
            "nether_chest",
            NetherChestMenu::new);

    public static void bootstrap() {
        // NO-OP
    }
}
