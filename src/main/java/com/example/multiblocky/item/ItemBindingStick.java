package com.example.multiblocky.item;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.block.MultiBlockyTab;
import com.example.multiblocky.gui.GuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

/**
 * 绑定棒 - 用于选择区域并创建自定义多方块结构蓝图
 * 
 * 使用流程：
 * 1. 右键第一个角点方块 - 记录起点坐标
 * 2. 右键第二个角点方块 - 记录终点坐标
 * 3. Shift+右键机器控制器 - 打开蓝图创建GUI
 */
public class ItemBindingStick extends Item {
    
    public ItemBindingStick() {
        this.setMaxStackSize(1);
        this.setCreativeTab(MultiBlockyTab.INSTANCE);
        this.setUnlocalizedName(MultiBlocky.MODID + ".binding_stick");
        this.setTextureName(MultiBlocky.MODID + ":binding_stick");
    }
    
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        
        // 检查是否是机器控制器
        net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x, y, z);
        boolean isController = tile instanceof com.example.multiblocky.tile.TileMachineController;
        
        // Shift+右键机器控制器 → 打开蓝图创建GUI
        if (player.isSneaking() && isController) {
            // 检查是否已经选择了两个角点
            if (!hasSelectionPoints(stack)) {
                player.addChatMessage(new ChatComponentTranslation("chat.binding_stick.no_selection"));
                return true;
            }
            
            // 记录控制器位置到NBT（用于后续生成config时找到控制器相对位置）
            if (!stack.hasTagCompound()) {
                stack.setTagCompound(new NBTTagCompound());
            }
            stack.getTagCompound().setInteger("ctrlX", x);
            stack.getTagCompound().setInteger("ctrlY", y);
            stack.getTagCompound().setInteger("ctrlZ", z);
            
            // 打开绑定棒的GUI（物品级GUI，不依赖TileEntity）
            player.openGui(MultiBlocky.instance, GuiHandler.GUI_BLUEPRINT_CREATOR, world, x, y, z);
            return true;
        }
        
        // 普通右键 → 记录选择的方块坐标
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        
        NBTTagCompound nbt = stack.getTagCompound();
        
        if (!nbt.hasKey("pos1X")) {
            // 第一次点击 - 记录第一个角点
            nbt.setInteger("pos1X", x);
            nbt.setInteger("pos1Y", y);
            nbt.setInteger("pos1Z", z);
            player.addChatMessage(new ChatComponentTranslation("chat.binding_stick.pos1_selected", x, y, z));
        } else if (!nbt.hasKey("pos2X")) {
            // 第二次点击 - 记录第二个角点
            nbt.setInteger("pos2X", x);
            nbt.setInteger("pos2Y", y);
            nbt.setInteger("pos2Z", z);
            player.addChatMessage(new ChatComponentTranslation("chat.binding_stick.pos2_selected", x, y, z));
        } else {
            // 已经有两个点，重置并记录新的第一个点
            nbt.removeTag("pos1X");
            nbt.removeTag("pos1Y");
            nbt.removeTag("pos1Z");
            nbt.removeTag("pos2X");
            nbt.removeTag("pos2Y");
            nbt.removeTag("pos2Z");
            
            nbt.setInteger("pos1X", x);
            nbt.setInteger("pos1Y", y);
            nbt.setInteger("pos1Z", z);
            player.addChatMessage(new ChatComponentTranslation("chat.binding_stick.selection_reset", x, y, z));
        }
        
        return true;
    }
    
    /**
     * 检查是否已经选择了两个角点
     */
    private boolean hasSelectionPoints(ItemStack stack) {
        if (!stack.hasTagCompound()) return false;
        NBTTagCompound nbt = stack.getTagCompound();
        return nbt.hasKey("pos1X") && nbt.hasKey("pos2X");
    }
    
    /**
     * 获取选区起点
     */
    public static int[] getPos1(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        NBTTagCompound nbt = stack.getTagCompound();
        if (!nbt.hasKey("pos1X")) return null;
        return new int[] {
            nbt.getInteger("pos1X"),
            nbt.getInteger("pos1Y"),
            nbt.getInteger("pos1Z")
        };
    }
    
    /**
     * 获取选区终点
     */
    public static int[] getPos2(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        NBTTagCompound nbt = stack.getTagCompound();
        if (!nbt.hasKey("pos2X")) return null;
        return new int[] {
            nbt.getInteger("pos2X"),
            nbt.getInteger("pos2Y"),
            nbt.getInteger("pos2Z")
        };
    }
    
    /**
     * 获取控制器位置
     */
    public static int[] getControllerPos(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        NBTTagCompound nbt = stack.getTagCompound();
        if (!nbt.hasKey("ctrlX")) return null;
        return new int[] {
            nbt.getInteger("ctrlX"),
            nbt.getInteger("ctrlY"),
            nbt.getInteger("ctrlZ")
        };
    }
    
    /**
     * 清除选区数据
     */
    public static void clearSelection(ItemStack stack) {
        if (stack.hasTagCompound()) {
            NBTTagCompound nbt = stack.getTagCompound();
            nbt.removeTag("pos1X");
            nbt.removeTag("pos1Y");
            nbt.removeTag("pos1Z");
            nbt.removeTag("pos2X");
            nbt.removeTag("pos2Y");
            nbt.removeTag("pos2Z");
            nbt.removeTag("ctrlX");
            nbt.removeTag("ctrlY");
            nbt.removeTag("ctrlZ");
        }
    }
    
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List tooltip, boolean advanced) {
        tooltip.add(net.minecraft.client.resources.I18n.format("item.binding_stick.usage"));
        tooltip.add(net.minecraft.client.resources.I18n.format("item.binding_stick.step1"));
        tooltip.add(net.minecraft.client.resources.I18n.format("item.binding_stick.step2"));
        tooltip.add(net.minecraft.client.resources.I18n.format("item.binding_stick.step3"));
        
        // 显示当前选区状态
        if (stack.hasTagCompound()) {
            NBTTagCompound nbt = stack.getTagCompound();
            if (nbt.hasKey("pos1X")) {
                int px = nbt.getInteger("pos1X");
                int py = nbt.getInteger("pos1Y");
                int pz = nbt.getInteger("pos1Z");
                tooltip.add(String.format("§7起点: (%d, %d, %d)", px, py, pz));
            }
            if (nbt.hasKey("pos2X")) {
                int px = nbt.getInteger("pos2X");
                int py = nbt.getInteger("pos2Y");
                int pz = nbt.getInteger("pos2Z");
                tooltip.add(String.format("§7终点: (%d, %d, %d)", px, py, pz));
            }
        }
    }
}
