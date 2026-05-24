package com.example.multiblocky.item;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.block.MultiBlockyTab;
import com.example.multiblocky.machine.MachineDefinition;
import com.example.multiblocky.machine.MachineDefinitionRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.List;

/**
 * 蓝图物品 - 用于记录和绑定特定的多方块结构
 * 
 * 功能：
 * 1. 右键点击机器控制器可记录该机器类型到蓝图中
 * 2. 持有蓝图时可以看到绑定的机器类型信息
 * 3. 用于后续的结构检测和催化剂系统
 */
public class ItemBlueprint extends Item {
    
    public ItemBlueprint() {
        this.setMaxStackSize(1);
        this.setCreativeTab(MultiBlockyTab.INSTANCE);
        this.setUnlocalizedName(MultiBlocky.MODID + ".blue_print");
        this.setTextureName(MultiBlocky.MODID + ":blue_print");
    }
    
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return false;
        
        // 检查是否是机器控制器
        net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof com.example.multiblocky.tile.TileMachineController) {
            com.example.multiblocky.tile.TileMachineController controller = 
                (com.example.multiblocky.tile.TileMachineController) tile;
            
            String machineId = controller.getMachineId();
            if (machineId != null && !machineId.isEmpty()) {
                MachineDefinition def = MachineDefinitionRegistry.get(machineId);
                if (def != null) {
                    // 将机器ID写入蓝图NBT
                    if (!stack.hasTagCompound()) {
                        stack.setTagCompound(new NBTTagCompound());
                    }
                    stack.getTagCompound().setString("BoundMachine", machineId);
                    stack.getTagCompound().setString("MachineName", def.getName());
                    
                    player.addChatMessage(new net.minecraft.util.ChatComponentText(
                        String.format(I18n.format("chat.blueprint.bound"), def.getName(), machineId)));
                    
                    return true;
                }
            }
        }
        
        return false;
    }
    
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("BoundMachine")) {
            String machineName = stack.getTagCompound().getString("MachineName");
            String machineId = stack.getTagCompound().getString("BoundMachine");
            tooltip.add(String.format(I18n.format("item.blueprint.bound_machine"), machineName));
            tooltip.add(String.format(I18n.format("item.blueprint.id"), machineId));
            
            // 显示催化剂信息（如果有）
            MachineDefinition def = MachineDefinitionRegistry.get(machineId);
            if (def != null && def.hasCatalyst()) {
                net.minecraft.item.ItemStack catalyst = def.getCatalyst();
                tooltip.add(String.format(I18n.format("item.blueprint.need_catalyst"), 
                    catalyst.getDisplayName(), catalyst.stackSize));
            }
        } else {
            tooltip.add(I18n.format("item.blueprint.unbound"));
        }
    }
    
    /**
     * 获取蓝图绑定的机器ID
     */
    public static String getBoundMachineId(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemBlueprint)) return null;
        if (!stack.hasTagCompound()) return null;
        return stack.getTagCompound().getString("BoundMachine");
    }
    
    /**
     * 检查蓝图是否已绑定
     */
    public static boolean isBound(ItemStack stack) {
        return getBoundMachineId(stack) != null;
    }
    
    /**
     * 清除蓝图绑定
     */
    public static void clearBinding(ItemStack stack) {
        if (stack != null && stack.hasTagCompound()) {
            stack.getTagCompound().removeTag("BoundMachine");
            stack.getTagCompound().removeTag("MachineName");
        }
    }
}
