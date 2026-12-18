package fuzs.netherchested.common.client.renderer.blockentity;

import fuzs.netherchested.common.NetherChested;
import fuzs.netherchested.common.world.level.block.entity.NetherChestBlockEntity;
import fuzs.puzzleslib.common.api.client.init.v2.model.ModelLayerFactory;
import fuzs.puzzleslib.common.api.client.renderer.v1.SingleChestRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

public class NetherChestRenderer extends SingleChestRenderer<NetherChestBlockEntity, ChestModel, SingleChestRenderer.SingleChestRenderState> {
    static final ModelLayerFactory MODEL_LAYERS = ModelLayerFactory.from(NetherChested.MOD_ID);
    public static final ModelLayerLocation NETHER_CHEST_MODEL_LAYER_LOCATION = MODEL_LAYERS.registerModelLayer(
            "nether_chest");
    public static final Identifier NETHER_CHEST_TEXTURE = NetherChested.id("nether");
    private static final SpriteId NETHER_CHEST_SPRITE = Sheets.CHEST_MAPPER.apply(NETHER_CHEST_TEXTURE);

    public NetherChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new ChestModel(context.bakeLayer(NETHER_CHEST_MODEL_LAYER_LOCATION)));
    }

    @Override
    protected SpriteId getChestSprite(NetherChestBlockEntity blockEntity) {
        return NETHER_CHEST_SPRITE;
    }
}
