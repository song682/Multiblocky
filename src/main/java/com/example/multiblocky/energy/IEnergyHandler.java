package com.example.multiblocky.energy;

/**
 * 能量处理接口，兼容RF能量
 */
public interface IEnergyHandler {
    
    /**
     * 接收能量
     * @param maxReceive 最大接收量
     * @param simulate 是否模拟
     * @return 实际接收量
     */
    int receiveEnergy(int maxReceive, boolean simulate);
    
    /**
     * 提取能量
     * @param maxExtract 最大提取量
     * @param simulate 是否模拟
     * @return 实际提取量
     */
    int extractEnergy(int maxExtract, boolean simulate);
    
    /**
     * 获取当前能量
     */
    int getEnergyStored();
    
    /**
     * 获取最大能量容量
     */
    int getMaxEnergyStored();
    
    /**
     * 是否可以接收能量
     */
    boolean canReceive();
    
    /**
     * 是否可以输出能量
     */
    boolean canExtract();
}
