package com.example.multiblocky.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 物品 IO 方块通用容器（物品输入 / 物品输出共用）。
 * 槽位数量由 TileEntity 的 getSizeInventory() 决定。
 */
public class ContainerItemPort extends Container {

    private final net.minecraft.inventory.IInventory tile;
    private final boolean isOutput;
    private final int machineSlotCount;

    public ContainerItemPort(InventoryPlayer playerInv,
                              net.minecraft.inventory.IInventory tile,
                              boolean isOutput) {
        this.tile            = tile;
        this.isOutput        = isOutput;
        this.machineSlotCount = tile.getSizeInventory();

        // 根据槽位数量计算布局
        int cols, rows, startX, startY;
        
        if (machineSlotCount <= 1) {
            // basic: 1 槽，位于 (79, 19)
            cols = 1; rows = 1;
            startX = 79; startY = 19;
        } else if (machineSlotCount <= 5) {
            // advanced: 5 槽，位于 (42/61/78/97/115, 19)
            cols = 5; rows = 1;
            startX = 42; startY = 19;
        } else if (machineSlotCount <= 9) {
            // super: 9 槽，位于 (7, 19)
            cols = 9; rows = 1;
            startX = 7; startY = 19;
        } else if (machineSlotCount <= 18) {
            // ultra: 18 槽（2*9），位于 (7, 19)
            cols = 9; rows = 2;
            startX = 7; startY = 19;
        } else {
            // ultimate: 27 槽（3*9），位于 (7, 19)
            cols = 9; rows = 3;
            startX = 7; startY = 19;
        }

        for (int i = 0; i < machineSlotCount; i++) {
            int col = i % cols;
            int row = i / cols;
            final int fi = i;
            if (isOutput) {
                // 输出槽不能手动放入
                addSlotToContainer(new Slot(tile, fi, startX + col * 18, startY + row * 18) {
                    @Override public boolean isItemValid(ItemStack s) { return false; }
                });
            } else {
                addSlotToContainer(new Slot(tile, fi, startX + col * 18, startY + row * 18));
            }
        }

        // 玩家背包位置根据机器槽位数量调整
        int invY;
        if (machineSlotCount <= 9) {
            invY = 50;
        } else if (machineSlotCount <= 18) {
            invY = 68;
        } else {
            invY = 83;
        }
        
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, invY + i * 18));
        for (int i = 0; i < 9; i++)
            addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, invY + 58));
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            int pStart = machineSlotCount;
            int total  = inventorySlots.size();
            if (index < pStart) {
                if (!mergeItemStack(stack, pStart, total, true)) return null;
            } else {
                if (!mergeItemStack(stack, 0, pStart, false)) return null;
            }
            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
        }
        return result;
    }
}
