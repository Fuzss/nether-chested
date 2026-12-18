package fuzs.netherchested.common.client.gui.screens.inventory;

import fuzs.netherchested.common.client.gui.AdvancedItemRenderer;
import fuzs.netherchested.common.world.inventory.LimitlessContainerUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class LimitlessContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final SlotWidget.TooltipProvider tooltipProvider = (Slot slot, ItemStack itemStack) -> {
        List<Component> tooltipLines = getTooltipFromItem(this.minecraft, itemStack);
        AdvancedItemRenderer.getStackSizeComponent(itemStack).ifPresent((Component component) -> {
            tooltipLines.add(tooltipLines.isEmpty() ? 0 : 1, component);
        });
        return Tooltip.createForItem(tooltipLines, itemStack);
    };

    public LimitlessContainerScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    public LimitlessContainerScreen(T menu, Inventory inventory, Component title, int imageWidth, int imageHeight) {
        super(menu, inventory, title, imageWidth, imageHeight);
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();

        for (Slot slot : this.menu.slots) {
            widgets.add(new LimitlessSlotWidget(slot,
                    this.minecraft,
                    this.imageWidth,
                    this.leftPos,
                    this.topPos,
                    this.tooltipProvider));
        }

        this.setSlotWidgets(widgets);
    }

    @Override
    public void updateQuickCrafting(SlotWidget slotWidget) {
        Slot slot = slotWidget.slot();
        ItemStack carried = this.menu.getCarried();
        if (this.isQuickCrafting && this.quickCraftSlots.size() > 1 && this.quickCraftSlots.contains(slotWidget) && !carried.isEmpty()) {
            if (LimitlessContainerUtils.canItemQuickReplace(slot, carried, true) && this.menu.canDragTo(slot)) {
                int maxSize = slot.getMaxStackSize(carried);
                int carry = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
                int newCount = LimitlessContainerUtils.getQuickCraftPlaceCount(this.quickCraftSlots, this.quickCraftingType, carried, slot) + carry;
                String overrideItemCount = null;
                if (newCount > maxSize) {
                    newCount = maxSize;
                    overrideItemCount = ChatFormatting.YELLOW.toString() + maxSize;
                }

                slotWidget.overrideItemToRender(carried.copyWithCount(newCount), overrideItemCount);
                return;
            }

            this.quickCraftSlots.remove(slotWidget);
            this.recalculateQuickCraftRemaining(slot);
        }

        slotWidget.overrideItemToRender(null, null);
    }

    /**
     * @see AbstractContainerScreen#recalculateQuickCraftRemaining()
     */
    private void recalculateQuickCraftRemaining(Slot targetSlot) {
        ItemStack carried = this.menu.getCarried();
        if (!carried.isEmpty() && this.isQuickCrafting) {
            if (this.quickCraftingType == 2) {
//                this.quickCraftingRemainder = carried.getMaxStackSize();
                this.quickCraftingRemainder = targetSlot.getMaxStackSize(carried);
            } else {
                this.quickCraftingRemainder = carried.getCount();

                for (SlotWidget slotWidget : this.quickCraftSlots) {
                    Slot slot = slotWidget.slot();
                    ItemStack slotItemStack = slot.getItem();
                    int carry = slotItemStack.isEmpty() ? 0 : slotItemStack.getCount();
//                    int maxSize = Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
                    int maxSize = Math.min(targetSlot.getMaxStackSize(carried), slot.getMaxStackSize(carried));
//                    int newCount = Math.min(AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(),
//                            this.quickCraftingType,
//                            carried) + carry, maxSize);
                    int newCount = Math.min(
                        LimitlessContainerUtils.getQuickCraftPlaceCount(this.quickCraftSlots, this.quickCraftingType, carried, slot) + carry, maxSize
                    );
                    this.quickCraftingRemainder -= newCount - carry;
                }
            }
        }
    }

    /**
     * @see net.minecraft.client.gui.screens.inventory.AbstractContainerScreen#extractFloatingItem(GuiGraphicsExtractor, ItemStack, int, int)
     */
    @Override
    public void extractFloatingItem(GuiGraphicsExtractor graphics, ItemStack carried, int x, int y) {
        graphics.item(carried, x, y);
//        graphics.itemDecorations(this.font, carried, x, y);
        AdvancedItemRenderer.itemDecorations(graphics, this.font, carried, x, y, null);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        SlotWidget slotWidget = this.getHoveredSlot();
        ItemStack carried = this.menu.getCarried();
        if (slotWidget != null && this.shouldAddSlotToQuickCraft(slotWidget, carried, this.doubleclick) && this.quickCraftSlots.add(slotWidget)) {
//            this.recalculateQuickCraftRemaining();
            this.recalculateQuickCraftRemaining(slotWidget.slot());
            return true;
        } else {
            return super.mouseDragged(event, dx, dy);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        SlotWidget slotWidget = this.getHoveredSlot();
        int slotId;
        if (this.hasClickedOutside(event.x(), event.y())) {
            slotId = -999;
        } else if (slotWidget != null) {
            slotId = slotWidget.slot().index;
        } else {
            slotId = -1;
        }

        if (this.handleDoublePress(slotWidget, this.doubleclick, event.hasShiftDown(), getContainerClickButton(event))) {
            this.doubleclick = false;
            this.isQuickCrafting = false;
            return false;
        }

        if (this.isQuickCrafting && this.quickCraftingButton != getContainerClickButton(event)) {
            this.isQuickCrafting = false;
            this.quickCraftSlots.clear();
            this.skipNextRelease = true;
            return true;
        }

        if (this.skipNextRelease) {
            this.skipNextRelease = false;
            return true;
        }

        if (this.isQuickCrafting && !this.quickCraftSlots.isEmpty()) {
            this.quickCraftToSlots();
        } else if (!this.menu.getCarried().isEmpty()) {
            this.releaseCarriedItem(
                slotWidget, slotId, getContainerClickButton(event), this.minecraft.options.keyPickItem.matchesMouse(event), event.hasShiftDown()
            );
        }

        this.isQuickCrafting = false;
//        return super.mouseReleased(event);
        return false;
    }

    /**
     * @see AbstractContainerScreen#handleDoublePress(SlotWidget, boolean, boolean, int)
     */
    @Override
    public boolean handleDoublePress(@Nullable SlotWidget slotWidget, boolean isDoublePress, boolean hasShiftDown, int button) {
        if (slotWidget != null && isDoublePress && button == 0 && this.menu.canTakeItemForPickAll(ItemStack.EMPTY, slotWidget.slot())) {
            int slotId = slotWidget.slot().index;
            if (!hasShiftDown) {
                this.slotClicked(slotWidget, slotId, button, ContainerInput.PICKUP_ALL);
            } else if (!this.lastQuickMoved.isEmpty()) {
                for (SlotGroup group : this.slotGroups) {
                    for (SlotWidget targetWidget : group.children()) {
                        Slot target = targetWidget.slot();
                        if (target.mayPickup(this.minecraft.player)
                            && target.hasItem()
                            && target.container == slotWidget.slot().container
                            && LimitlessContainerUtils.canItemQuickReplace(target, this.lastQuickMoved, true)) {
                            this.slotClicked(targetWidget, target.index, button, ContainerInput.QUICK_MOVE);
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldAddSlotToQuickCraft(SlotWidget slotWidget, ItemStack carried, boolean doublePress) {
//        return this.isQuickCrafting && !carried.isEmpty() && (carried.getCount() > this.quickCraftSlots.size()
//                || this.quickCraftingType == 2) && AbstractContainerMenu.canItemQuickReplace(slot, carried, true)
//                && slot.mayPlace(carried) && this.menu.canDragTo(slot);
        return this.isQuickCrafting
            && !carried.isEmpty()
            && (carried.getCount() > this.quickCraftSlots.size() || this.quickCraftingType == 2)
            && LimitlessContainerUtils.canItemQuickReplace(slotWidget.slot(), carried, true)
            && slotWidget.slot().mayPlace(carried)
            && this.menu.canDragTo(slotWidget.slot())
            && !doublePress;
    }

    private @Nullable SlotWidget getSlotWidget(Slot slot) {
        for (GuiEventListener child : this.children()) {
            if (child instanceof SlotGroup slotGroup) {
                for (SlotWidget slotWidget : slotGroup.children()) {
                    if (slotWidget.slot() == slot) {
                        return slotWidget;
                    }
                }
            }
        }

        return null;
    }
}
