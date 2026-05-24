package com.example.multiblocky.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * 流体 IO 方块容器（流体输入 / 流体输出共用）。
 * 无物品槽，仅持有对 FluidTank 的引用供 GUI 读取。
 */
public class ContainerFluidPort extends Container {

    private final FluidTankHolder tile;

    public ContainerFluidPort(InventoryPlayer playerInv, FluidTankHolder tile) {
        this.tile = tile;

        // 玩家背包
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                addSlotToContainer(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++)
            addSlotToContainer(new Slot(playerInv, i, 8 + i * 18, 142));
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.canPlayerInteract(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null; // 无机器槽，不需要转移
    }

    public FluidTank getTank() { return tile.getTank(); }

    /** 流体容器的 Tile 接口 */
    public interface FluidTankHolder {
        FluidTank getTank();
        boolean canPlayerInteract(EntityPlayer player);
    }
}
