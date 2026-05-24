package com.example.multiblocky.gui;

import com.example.multiblocky.energy.EnergyStorage;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 能量 IO 方块通用容器和 GUI（能量输入 / 能量输出共用）。
 * 无物品槽，中央展示能量条。
 */
public class ContainerEnergyPort extends Container {

    private final EnergyPortHolder tile;

    public ContainerEnergyPort(InventoryPlayer playerInv, EnergyPortHolder tile) {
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
    public ItemStack transferStackInSlot(EntityPlayer player, int index) { return null; }

    public EnergyPortHolder getTile() { return tile; }

    /** 能量容器的 Tile 接口 */
    public interface EnergyPortHolder {
        int getEnergyStored();
        int getMaxEnergyStored();
        boolean canPlayerInteract(EntityPlayer player);
    }
}
