package com.example.multiblocky.network;

import com.example.multiblocky.tile.TileMachineController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * 服务端 → 客户端：同步 TileMachineController 的运行时状态。
 * 1.7.10 中直接在网络线程写 TileEntity 字段是安全的（字段赋值原子操作）。
 */
public class PacketControllerSync implements IMessage, IMessageHandler<PacketControllerSync, IMessage> {

    private int x, y, z;
    private int dimId;
    private boolean formed;
    private int progress, maxProgress;
    private int energyStored, maxEnergyStored;
    private int energyOutput;

    public PacketControllerSync() {}

    public PacketControllerSync(TileMachineController tile) {
        this.x               = tile.xCoord;
        this.y               = tile.yCoord;
        this.z               = tile.zCoord;
        this.dimId           = tile.getWorldObj().provider.dimensionId;
        this.formed          = tile.isFormed();
        this.progress        = tile.getProgress();
        this.maxProgress     = tile.getMaxProgress();
        this.energyStored    = tile.getEnergyStored();
        this.maxEnergyStored = tile.getMaxEnergyStored();
        this.energyOutput    = tile.getCurrentEnergyOutput();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x); buf.writeInt(y); buf.writeInt(z);
        buf.writeInt(dimId);
        buf.writeBoolean(formed);
        buf.writeInt(progress); buf.writeInt(maxProgress);
        buf.writeInt(energyStored); buf.writeInt(maxEnergyStored);
        buf.writeInt(energyOutput);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt(); y = buf.readInt(); z = buf.readInt();
        dimId           = buf.readInt();
        formed          = buf.readBoolean();
        progress        = buf.readInt(); maxProgress     = buf.readInt();
        energyStored    = buf.readInt(); maxEnergyStored = buf.readInt();
        energyOutput    = buf.readInt();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IMessage onMessage(final PacketControllerSync msg, MessageContext ctx) {
        // func_152344_a 是 1.7.10 Minecraft 的主线程调度方法（对应现代版的 addScheduledTask）
        Minecraft.getMinecraft().func_152344_a(new Runnable() {
            @Override
            public void run() {
                World world = Minecraft.getMinecraft().theWorld;
                if (world == null || world.provider.dimensionId != msg.dimId) return;
                TileEntity te = world.getTileEntity(msg.x, msg.y, msg.z);
                if (te instanceof TileMachineController) {
                    TileMachineController ctrl = (TileMachineController) te;
                    ctrl.setFormed(msg.formed);
                    ctrl.setProgressClient(msg.progress, msg.maxProgress);
                    ctrl.setEnergyClient(msg.energyStored, msg.maxEnergyStored);
                    ctrl.setCurrentEnergyOutputClient(msg.energyOutput);
                }
            }
        });
        return null;
    }
}
