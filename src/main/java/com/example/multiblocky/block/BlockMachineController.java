package com.example.multiblocky.block;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.gui.GuiHandler;
import com.example.multiblocky.tile.TileMachineController;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockMachineController extends BlockContainer {
    
    // 各面纹理
    private IIcon iconFront;      // 正面 - 带屏幕
    private IIcon iconSide;       // 侧面
    private IIcon iconTop;        // 顶面
    private IIcon iconBottom;     // 底面
    
    public BlockMachineController() {
        super(Material.iron);
        this.setHardness(3.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypeMetal);
        this.setCreativeTab(MultiBlockyTab.INSTANCE);
    }
    
    @Override
    public void registerBlockIcons(IIconRegister register) {
        // 注册各面纹理
        iconFront = register.registerIcon(MultiBlocky.MODID + ":machine_controller_front");
        iconSide = register.registerIcon(MultiBlocky.MODID + ":machine_controller_side");
        iconTop = register.registerIcon(MultiBlocky.MODID + ":machine_controller_top");
        iconBottom = register.registerIcon(MultiBlocky.MODID + ":machine_controller_bottom");
        // 默认方块纹理
        this.blockIcon = iconSide;
    }
    
    @Override
    public IIcon getIcon(int side, int meta) {
        // meta存储朝向: 0=南, 1=西, 2=北, 3=东
        int facing = meta & 3;
        
        // 确定哪一面是正面
        int frontSide = 2; // 默认北面是正面
        if (facing == 0) frontSide = 3; // 南
        else if (facing == 1) frontSide = 4; // 西
        else if (facing == 2) frontSide = 2; // 北
        else if (facing == 3) frontSide = 5; // 东
        
        if (side == frontSide) {
            return iconFront;
        } else if (side == 0) {
            return iconBottom;
        } else if (side == 1) {
            return iconTop;
        } else {
            return iconSide;
        }
    }
    
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        // 根据玩家朝向设置方块朝向，让正面朝向玩家
        int facing = MathHelper.floor_double((double)(placer.rotationYaw * 4.0F / 360.0F) + 2.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, facing, 2);
    }
    
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileMachineController();
    }
    
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileMachineController) {
                player.openGui(MultiBlocky.instance, GuiHandler.GUI_MACHINE_CONTROLLER, world, x, y, z);
            }
        }
        return true;
    }
}
