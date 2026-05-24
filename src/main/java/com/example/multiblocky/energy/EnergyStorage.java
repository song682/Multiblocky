package com.example.multiblocky.energy;

import net.minecraft.nbt.NBTTagCompound;

/**
 * 能量存储实现
 */
public class EnergyStorage implements IEnergyHandler {
    
    protected int energy;
    protected int capacity;
    protected int maxReceive;
    protected int maxExtract;
    
    public EnergyStorage(int capacity) {
        this(capacity, capacity, capacity);
    }
    
    public EnergyStorage(int capacity, int maxTransfer) {
        this(capacity, maxTransfer, maxTransfer);
    }
    
    public EnergyStorage(int capacity, int maxReceive, int maxExtract) {
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }
    
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int energyReceived = Math.min(capacity - energy, Math.min(this.maxReceive, maxReceive));
        if (!simulate) {
            energy += energyReceived;
        }
        return energyReceived;
    }
    
    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int energyExtracted = Math.min(energy, Math.min(this.maxExtract, maxExtract));
        if (!simulate) {
            energy -= energyExtracted;
        }
        return energyExtracted;
    }
    
    @Override
    public int getEnergyStored() {
        return energy;
    }
    
    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }
    
    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }
    
    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }
    
    public void setEnergyStored(int energy) {
        this.energy = energy;
        if (this.energy > capacity) {
            this.energy = capacity;
        } else if (this.energy < 0) {
            this.energy = 0;
        }
    }
    
    public void readFromNBT(NBTTagCompound nbt) {
        this.energy = nbt.getInteger("Energy");
    }
    
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("Energy", energy);
    }
}
