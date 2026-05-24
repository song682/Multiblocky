package com.example.multiblocky.tile;

import com.example.multiblocky.gui.ContainerFluidPort;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * 流体输出 TileEntity。每 tick 尝试推送流体到相邻方块。
 */
public class TileFluidOutput extends TileEntity implements IFluidHandler, ContainerFluidPort.FluidTankHolder {

    private int tier = 0;
    private FluidTank tank;

    private static final int[] CAPACITIES = {4000, 8000, 16000, 32000, 64000};

    public TileFluidOutput() {
        this.tank = new FluidTank(CAPACITIES[0]);
    }

    public void setTier(int tier) {
        if (tier >= 0 && tier < CAPACITIES.length) {
            this.tier = tier;
            FluidStack fluid = tank.getFluid();
            this.tank = new FluidTank(CAPACITIES[tier]);
            if (fluid != null) this.tank.fill(fluid, true);
        }
    }

    public int getTier() { return tier; }

    @Override public FluidTank getTank() { return tank; }
    @Override public boolean canPlayerInteract(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64.0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.tier = nbt.getInteger("Tier");
        setTier(tier);
        tank.readFromNBT(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("Tier", tier);
        tank.writeToNBT(nbt);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        FluidStack fluid = tank.getFluid();
        if (fluid == null || fluid.amount <= 0) return;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = worldObj.getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            if (te instanceof IFluidHandler && te != this) {
                IFluidHandler handler = (IFluidHandler) te;
                int toSend = Math.min(fluid.amount, 1000);
                int filled = handler.fill(dir.getOpposite(), new FluidStack(fluid.getFluid(), toSend), true);
                if (filled > 0) { tank.drain(filled, true); break; }
            }
        }
    }

    @Override public int fill(ForgeDirection from, FluidStack resource, boolean doFill) { return tank.fill(resource, doFill); }
    @Override public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (resource == null || tank.getFluid() == null || !tank.getFluid().isFluidEqual(resource)) return null;
        return tank.drain(resource.amount, doDrain);
    }
    @Override public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) { return tank.drain(maxDrain, doDrain); }
    @Override public boolean canFill(ForgeDirection from, Fluid fluid) { return true; }
    @Override public boolean canDrain(ForgeDirection from, Fluid fluid) { return true; }
    @Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return new FluidTankInfo[]{tank.getInfo()}; }
}
