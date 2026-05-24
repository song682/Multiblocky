package com.example.multiblocky.gui;

import com.example.multiblocky.tile.TileMachineController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 机器控制器容器。
 *
 * <p>物品槽布局由机器 JSON 中 gui.elements 的 ITEM_SLOT 元素决定，
 * 若 JSON 中没有，则使用默认 4 输入 + 4 输出布局。</p>
 */
public class ContainerMachineController extends Container {

    private final TileMachineController tile;
    private int machineSlotCount = 0;

    public ContainerMachineController(InventoryPlayer playerInv, TileMachineController tile) {
        this.tile = tile;

        // ── 机器物品槽 ─────────────────────────────────────────────────────
        GuiConfig cfg = tile.getGuiConfig();
        int slotIdx = 0;
        for (GuiConfig.Element el : cfg.elements) {
            if (el.type == GuiConfig.ElementType.ITEM_SLOT) {
                final int finalSlot = slotIdx;
                final boolean isInput = el.isInput;
                addSlotToContainer(new Slot(tile, finalSlot, el.x, el.y) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return isInput; // 输入槽才接受物品
                    }
                });
                slotIdx++;
                machineSlotCount++;
            }
        }

        // 如果 JSON 中没有定义任何物品槽，使用默认 4 输入 + 4 输出
        if (machineSlotCount == 0) {
            addDefaultSlots();
        }

        // ── 玩家背包 ────────────────────────────────────────────────────────
        int invY = cfg.height - 82;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, invY + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, invY + 58));
        }
    }

    private void addDefaultSlots() {
        // 4 个输入槽 (第 0-3)
        for (int i = 0; i < 4; i++) {
            final int si = i;
            addSlotToContainer(new Slot(tile, si, 44 + (i % 2) * 18, 17 + (i / 2) * 18) {
                @Override public boolean isItemValid(ItemStack s) { return true; }
            });
        }
        // 4 个输出槽 (第 4-7)
        for (int i = 0; i < 4; i++) {
            final int si = 4 + i;
            addSlotToContainer(new Slot(tile, si, 116 + (i % 2) * 18, 17 + (i / 2) * 18) {
                @Override public boolean isItemValid(ItemStack s) { return false; }
            });
        }
        machineSlotCount = 8;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.canPlayerUse(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack itemstack = null;
        Slot slot = (Slot) this.inventorySlots.get(slotIndex);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            itemstack = stack.copy();

            int totalSlots = this.inventorySlots.size();
            int playerStart = machineSlotCount;

            if (slotIndex < playerStart) {
                // 从机器槽 → 背包
                if (!this.mergeItemStack(stack, playerStart, totalSlots, true)) return null;
            } else {
                // 从背包 → 机器输入槽
                if (!this.mergeItemStack(stack, 0, machineSlotCount, false)) return null;
            }

            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
        }
        return itemstack;
    }
}
