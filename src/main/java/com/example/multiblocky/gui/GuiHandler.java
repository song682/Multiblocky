package com.example.multiblocky.gui;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.tile.*;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * GUI 处理器 - 负责所有方块的 GUI 路由。
 *
 * GUI ID 分配：
 *   0 - 机器控制器
 *   1 - 物品输入
 *   2 - 物品输出
 *   3 - 流体输入
 *   4 - 流体输出
 *   5 - 能量输入
 *   6 - 能量输出
 *   7 - 蓝图创建器
 */
public class GuiHandler implements IGuiHandler {

    public static final int GUI_MACHINE_CONTROLLER  = 0;
    public static final int GUI_ITEM_INPUT          = 1;
    public static final int GUI_ITEM_OUTPUT         = 2;
    public static final int GUI_FLUID_INPUT         = 3;
    public static final int GUI_FLUID_OUTPUT        = 4;
    public static final int GUI_ENERGY_INPUT        = 5;
    public static final int GUI_ENERGY_OUTPUT       = 6;
    public static final int GUI_BLUEPRINT_CREATOR   = 7;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        // 物品级GUI（不需要TileEntity）
        switch (id) {
            case GUI_BLUEPRINT_CREATOR:
                return new ContainerBlueprintCreator(player.inventory);
        }

        // 方块级GUI（需要TileEntity）
        TileEntity te = world.getTileEntity(x, y, z);
        if (te == null) return null;

        switch (id) {
            case GUI_MACHINE_CONTROLLER:
                if (te instanceof TileMachineController)
                    return new ContainerMachineController(player.inventory, (TileMachineController) te);
                break;

            case GUI_ITEM_INPUT:
                if (te instanceof TileItemInput)
                    return new ContainerItemPort(player.inventory, (TileItemInput) te, false);
                break;

            case GUI_ITEM_OUTPUT:
                if (te instanceof TileItemOutput)
                    return new ContainerItemPort(player.inventory, (TileItemOutput) te, true);
                break;

            case GUI_FLUID_INPUT:
                if (te instanceof TileFluidInput)
                    return new ContainerFluidPort(player.inventory, (TileFluidInput) te);
                break;

            case GUI_FLUID_OUTPUT:
                if (te instanceof TileFluidOutput)
                    return new ContainerFluidPort(player.inventory, (TileFluidOutput) te);
                break;

            case GUI_ENERGY_INPUT:
                if (te instanceof TileEnergyInput)
                    return new ContainerEnergyPort(player.inventory, (TileEnergyInput) te);
                break;

            case GUI_ENERGY_OUTPUT:
                if (te instanceof TileEnergyOutput)
                    return new ContainerEnergyPort(player.inventory, (TileEnergyOutput) te);
                break;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        // 物品级GUI（不需要TileEntity）
        switch (id) {
            case GUI_BLUEPRINT_CREATOR:
                return new GuiBlueprintCreator(new ContainerBlueprintCreator(player.inventory));
        }

        // 方块级GUI（需要TileEntity）
        TileEntity te = world.getTileEntity(x, y, z);
        if (te == null) return null;

        switch (id) {
            case GUI_MACHINE_CONTROLLER:
                if (te instanceof TileMachineController) {
                    TileMachineController ctrl = (TileMachineController) te;
                    return new GuiMachineController(
                        new ContainerMachineController(player.inventory, ctrl), ctrl);
                }
                break;

            case GUI_ITEM_INPUT:
                if (te instanceof TileItemInput) {
                    TileItemInput tile = (TileItemInput) te;
                    return new GuiItemPort(
                        new ContainerItemPort(player.inventory, tile, false),
                        tile, "tile.multiblocky.item_input.name");
                }
                break;

            case GUI_ITEM_OUTPUT:
                if (te instanceof TileItemOutput) {
                    TileItemOutput tile = (TileItemOutput) te;
                    return new GuiItemPort(
                        new ContainerItemPort(player.inventory, tile, true),
                        tile, "tile.multiblocky.item_output.name");
                }
                break;

            case GUI_FLUID_INPUT:
                if (te instanceof TileFluidInput) {
                    TileFluidInput tile = (TileFluidInput) te;
                    return new GuiFluidPort(
                        new ContainerFluidPort(player.inventory, tile),
                        "tile.multiblocky.fluid_input.name");
                }
                break;

            case GUI_FLUID_OUTPUT:
                if (te instanceof TileFluidOutput) {
                    TileFluidOutput tile = (TileFluidOutput) te;
                    return new GuiFluidPort(
                        new ContainerFluidPort(player.inventory, tile),
                        "tile.multiblocky.fluid_output.name");
                }
                break;

            case GUI_ENERGY_INPUT:
                if (te instanceof TileEnergyInput) {
                    TileEnergyInput tile = (TileEnergyInput) te;
                    return new GuiEnergyPort(
                        new ContainerEnergyPort(player.inventory, tile),
                        "tile.multiblocky.energy_input.name");
                }
                break;

            case GUI_ENERGY_OUTPUT:
                if (te instanceof TileEnergyOutput) {
                    TileEnergyOutput tile = (TileEnergyOutput) te;
                    return new GuiEnergyPort(
                        new ContainerEnergyPort(player.inventory, tile),
                        "tile.multiblocky.energy_output.name");
                }
                break;
        }
        return null;
    }

    public static void register() {
        cpw.mods.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(
            MultiBlocky.instance, new GuiHandler());
    }
}
