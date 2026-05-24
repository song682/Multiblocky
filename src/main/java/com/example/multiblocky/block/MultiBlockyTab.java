package com.example.multiblocky.block;

import com.example.multiblocky.common.registry.BlockRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class MultiBlockyTab {
    
    public static final CreativeTabs INSTANCE = new CreativeTabs("multiblocky") {
        @Override
        public Item getTabIconItem() {
            return Item.getItemFromBlock(BlockRegistry.machineController);
        }
    };
}
