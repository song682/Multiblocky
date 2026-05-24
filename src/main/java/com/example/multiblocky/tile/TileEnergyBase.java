package com.example.multiblocky.tile;

import com.example.multiblocky.energy.EnergyStorage;
import com.example.multiblocky.energy.IEnergyHandler;
import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyProvider;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import cpw.mods.fml.common.Optional;

/**
 * 能量TileEntity基类，兼容RF能量
 * 使用@Optional实现软依赖CoFHCore
 */
@Optional.InterfaceList({
    @Optional.Interface(iface = "cofh.api.energy.IEnergyReceiver", modid = "CoFHCore"),
    @Optional.Interface(iface = "cofh.api.energy.IEnergyProvider", modid = "CoFHCore")
})
public class TileEnergyBase extends TileEntity implements IEnergyHandler, IEnergyReceiver, IEnergyProvider {
    
    protected EnergyStorage energyStorage;
    
    public TileEnergyBase(int capacity) {
        this.energyStorage = new EnergyStorage(capacity);
    }
    
    public TileEnergyBase(int capacity, int maxTransfer) {
        this.energyStorage = new EnergyStorage(capacity, maxTransfer);
    }
    
    public TileEnergyBase(int capacity, int maxReceive, int maxExtract) {
        this.energyStorage = new EnergyStorage(capacity, maxReceive, maxExtract);
    }
    
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        energyStorage.readFromNBT(nbt);
    }
    
    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        energyStorage.writeToNBT(nbt);
    }
    
    // IEnergyHandler 实现
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = energyStorage.receiveEnergy(maxReceive, simulate);
        if (!simulate && received > 0) {
            markDirty();
        }
        return received;
    }
    
    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = energyStorage.extractEnergy(maxExtract, simulate);
        if (!simulate && extracted > 0) {
            markDirty();
        }
        return extracted;
    }
    
    @Override
    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }
    
    @Override
    public int getMaxEnergyStored() {
        return energyStorage.getMaxEnergyStored();
    }
    
    @Override
    public boolean canReceive() {
        return energyStorage.canReceive();
    }
    
    @Override
    public boolean canExtract() {
        return energyStorage.canExtract();
    }
    
    // CoFH RF API 实现 (使用@Optional)
    @Optional.Method(modid = "CoFHCore")
    @Override
    public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
        return receiveEnergy(maxReceive, simulate);
    }
    
    @Optional.Method(modid = "CoFHCore")
    @Override
    public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
        return extractEnergy(maxExtract, simulate);
    }
    
    @Optional.Method(modid = "CoFHCore")
    @Override
    public int getEnergyStored(ForgeDirection from) {
        return getEnergyStored();
    }
    
    @Optional.Method(modid = "CoFHCore")
    @Override
    public int getMaxEnergyStored(ForgeDirection from) {
        return getMaxEnergyStored();
    }
    
    @Optional.Method(modid = "CoFHCore")
    @Override
    public boolean canConnectEnergy(ForgeDirection from) {
        return canReceive() || canExtract();
    }
}
