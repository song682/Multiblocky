package com.example.multiblocky.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 蓝图创建器容器（物品级GUI，不依赖TileEntity）
 * 
 * 槽位布局：
 * - 槽0: 催化剂输入（可选） (24, 41)
 * - 槽1: 纸张输入            (62, 41)
 * - 槽2: 蓝色染料输入         (80, 41)
 * - 槽3: 蓝图输出            (134, 41)
 */
public class ContainerBlueprintCreator extends Container {

    /** 虚拟背包，存放GUI中4个槽位的物品 */
    private final InventoryBasic craftInventory;
    private final EntityPlayer player;
    
    // 槽位索引
    public static final int SLOT_CATALYST = 0;
    public static final int SLOT_PAPER = 1;
    public static final int SLOT_DYE = 2;
    public static final int SLOT_OUTPUT = 3;

    public ContainerBlueprintCreator(InventoryPlayer playerInv) {
        this.player = playerInv.player;
        this.craftInventory = new InventoryBasic("BlueprintCreator", false, 4);

        // 催化剂输入槽 (24, 41)
        addSlotToContainer(new Slot(craftInventory, SLOT_CATALYST, 24, 41) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return true; // 催化剂可选，任何物品都可以
            }
        });

        // 纸张输入槽 (62, 41)
        addSlotToContainer(new Slot(craftInventory, SLOT_PAPER, 62, 41) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == net.minecraft.init.Items.paper;
            }
        });

        // 蓝色染料输入槽 (80, 41)
        addSlotToContainer(new Slot(craftInventory, SLOT_DYE, 80, 41) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidBlueDye(stack);
            }
        });

        // 蓝图输出槽 (134, 41)
        addSlotToContainer(new Slot(craftInventory, SLOT_OUTPUT, 134, 41) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false; // 输出槽不接受物品
            }
        });

        // 玩家背包 (3行)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        // 快捷栏
        for (int i = 0; i < 9; i++) {
            addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, 142));
        }
    }

    /**
     * 检查是否为有效的蓝色染料
     */
    private static boolean isValidBlueDye(ItemStack stack) {
        if (stack == null) return false;
        // minecraft:dye meta=4 是青金石（蓝色染料）
        return stack.getItem() == net.minecraft.init.Items.dye && stack.getItemDamage() == 4;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        
        // 关闭GUI时，将未取出的物品返还给玩家
        if (!player.worldObj.isRemote) {
            for (int i = 0; i < craftInventory.getSizeInventory(); i++) {
                ItemStack stack = craftInventory.getStackInSlot(i);
                if (stack != null) {
                    player.dropPlayerItemWithRandomChoice(stack, false);
                }
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack result = null;
        Slot slot = (Slot) inventorySlots.get(slotIndex);

        if (slot != null && slot.getHasStack()) {
            ItemStack stackInSlot = slot.getStack();
            result = stackInSlot.copy();

            if (slotIndex < 4) {
                // 从GUI槽移到背包
                if (!mergeItemStack(stackInSlot, 4, inventorySlots.size(), true)) {
                    return null;
                }
            } else {
                // 从背包移到GUI槽
                if (stackInSlot.getItem() == net.minecraft.init.Items.paper) {
                    if (!mergeItemStack(stackInSlot, SLOT_PAPER, SLOT_PAPER + 1, false)) {
                        return null;
                    }
                } else if (isValidBlueDye(stackInSlot)) {
                    if (!mergeItemStack(stackInSlot, SLOT_DYE, SLOT_DYE + 1, false)) {
                        return null;
                    }
                } else {
                    // 其他物品放入催化剂槽
                    if (!mergeItemStack(stackInSlot, SLOT_CATALYST, SLOT_CATALYST + 1, false)) {
                        return null;
                    }
                }
            }

            if (stackInSlot.stackSize <= 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }

            if (stackInSlot.stackSize == result.stackSize) {
                return null;
            }

            slot.onPickupFromSlot(player, stackInSlot);
        }

        return result;
    }
    
    /**
     * 获取虚拟背包（GUI用）
     */
    public IInventory getCraftInventory() {
        return craftInventory;
    }
    
    /**
     * 获取持有者玩家
     */
    public EntityPlayer getPlayer() {
        return player;
    }
}
