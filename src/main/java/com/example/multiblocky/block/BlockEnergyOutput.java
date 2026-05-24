package com.example.multiblocky.block;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.gui.GuiHandler;
import com.example.multiblocky.tile.TileEnergyOutput;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

@SuppressWarnings({"rawtypes", "unchecked"})
public class BlockEnergyOutput extends BlockContainer {

    private static final String[] TIER_NAMES = {"basic", "advanced", "super", "ultra", "ultimate"};
    private IIcon[] iconsFront = new IIcon[5];
    private IIcon iconSide;

    public BlockEnergyOutput() {
        super(Material.iron);
        setHardness(2.0F); setResistance(5.0F);
        setStepSound(soundTypeMetal);
        setCreativeTab(MultiBlockyTab.INSTANCE);
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        for (int i = 0; i < 5; i++)
            iconsFront[i] = reg.registerIcon(MultiBlocky.MODID + ":energy_output_front_" + TIER_NAMES[i]);
        iconSide = reg.registerIcon(MultiBlocky.MODID + ":energy_output");
        blockIcon = iconSide;
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        int tier = Math.min(meta & 7, 4);
        return side == 2 ? iconsFront[tier] : iconSide;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < 5; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        TileEnergyOutput tile = new TileEnergyOutput();
        tile.setTier(meta); return tile;
    }

    @Override
    public int damageDropped(int meta) { return meta; }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z,
                                     EntityPlayer player, int side, float fx, float fy, float fz) {
        if (!world.isRemote) {
            player.openGui(MultiBlocky.instance, GuiHandler.GUI_ENERGY_OUTPUT, world, x, y, z);
        }
        return true;
    }

    @Override public boolean hasTileEntity(int meta) { return true; }
}
