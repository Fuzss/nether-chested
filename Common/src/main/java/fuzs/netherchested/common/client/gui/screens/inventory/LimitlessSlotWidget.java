package fuzs.netherchested.common.client.gui.screens.inventory;

import fuzs.netherchested.common.client.gui.AdvancedItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LimitlessSlotWidget extends SlotWidget {

    public LimitlessSlotWidget(Slot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos, TooltipProvider tooltipProvider) {
        super(slot, minecraft, containerWidth, leftPos, topPos, tooltipProvider);
    }

    /**
     * @see net.minecraft.client.gui.components.inventory.SlotWidget#extractWidgetRenderState(GuiGraphicsExtractor)
     */
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        if (this.slot.isActive()) {
            int itemX = this.getX() + 1;
            int itemY = this.getY() + 1;
            this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
            ItemStack itemStackToRender = this.overrideItemStack != null ? this.overrideItemStack : this.slot.getItem();
            if (itemStackToRender.isEmpty()) {
                Identifier icon = this.slot.getNoItemIcon();
                if (icon != null) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, icon, itemX, itemY, 16, 16);
                    this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
                    return;
                }
            }

            if (this.overrideItemStack != null) {
                graphics.fill(itemX, itemY, itemX + 16, itemY + 16, -2130706433);
            }

            int seed = this.slot.x + this.slot.y * this.containerWidth;
            if (this.slot.isFake()) {
                graphics.fakeItem(itemStackToRender, itemX, itemY, seed);
            } else {
                graphics.item(itemStackToRender, itemX, itemY, seed);
            }

//            graphics.itemDecorations(this.font, itemStackToRender, itemX, itemY, this.overrideItemCount);
            AdvancedItemRenderer.itemDecorations(graphics, this.font, itemStackToRender, itemX, itemY, this.overrideItemCount);
            this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        }
    }
}
