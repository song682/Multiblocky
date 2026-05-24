package com.example.multiblocky.block;

import com.example.multiblocky.MultiBlocky;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockMachineCasing extends Block {
    
    public BlockMachineCasing() {
        super(Material.iron);
        this.setHardness(3.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypeMetal);
        this.setCreativeTab(MultiBlockyTab.INSTANCE);
    }
}
