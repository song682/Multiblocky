package com.example.multiblocky.network;

import com.example.multiblocky.tile.TileMachineController;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;

/**
 * 客户端 → 服务端：切换机器运行状态（启动/停止）。
 */
public class PacketToggleMachine implements IMessage, IMessageHandler<PacketToggleMachine, IMessage> {

    private int x, y, z;

    public PacketToggleMachine() {}

    public PacketToggleMachine(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
    }

    @Override
    public IMessage onMessage(PacketToggleMachine msg, MessageContext ctx) {
        TileEntity te = ctx.getServerHandler().playerEntity.worldObj.getTileEntity(msg.x, msg.y, msg.z);
        if (te instanceof TileMachineController) {
            TileMachineController controller = (TileMachineController) te;
            controller.toggleRunning();
        }
        return null;
    }
}
