package com.example.multiblocky.tile;

import com.example.multiblocky.energy.EnergyStorage;
import com.example.multiblocky.gui.ContainerEnergyPort;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 能量输入 TileEntity。
 * 每 tick 尝试把内部储能推送给相邻可接收方块。
 */
public class TileEnergyInput extends TileEnergyBase implements ContainerEnergyPort.EnergyPortHolder {

    private int tier = 0;
    private static final int[] CAPACITIES     = {10000, 50000, 100000, 500000, 1000000};
    private static final int[] TRANSFER_RATES = {100,   500,   1000,   5000,   10000};

    public TileEnergyInput() {
        super(CAPACITIES[0], TRANSFER_RATES[0], 0);
    }

    public void setTier(int tier) {
        if (tier >= 0 && tier < CAPACITIES.length) {
            this.tier = tier;
            this.energyStorage = new EnergyStorage(CAPACITIES[tier], TRANSFER_RATES[tier], 0);
        }
    }

    public int getTier() { return tier; }

    @Override public boolean canPlayerInteract(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64.0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.tier = nbt.getInteger("Tier");
        setTier(tier);
        energyStorage.readFromNBT(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("Tier", tier);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            net.minecraft.tileentity.TileEntity te = worldObj.getTileEntity(
                xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            if (te instanceof com.example.multiblocky.energy.IEnergyHandler) {
                com.example.multiblocky.energy.IEnergyHandler h =
                    (com.example.multiblocky.energy.IEnergyHandler) te;
                if (h.canReceive()) {
                    int toSend = extractEnergy(TRANSFER_RATES[tier], true);
                    if (toSend > 0) {
                        int accepted = h.receiveEnergy(toSend, false);
                        extractEnergy(accepted, false);
                    }
                }
            }
        }
    }
}
