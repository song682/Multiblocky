package com.example.multiblocky.common.registry;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.block.BlockMachineController;
import com.example.multiblocky.block.BlockMachineCasing;
import com.example.multiblocky.block.BlockEnergyInput;
import com.example.multiblocky.block.BlockEnergyOutput;
import com.example.multiblocky.block.BlockItemInput;
import com.example.multiblocky.block.BlockItemOutput;
import com.example.multiblocky.block.BlockFluidInput;
import com.example.multiblocky.block.BlockFluidOutput;
import com.example.multiblocky.tile.TileMachineController;
import com.example.multiblocky.tile.TileEnergyInput;
import com.example.multiblocky.tile.TileEnergyOutput;
import com.example.multiblocky.tile.TileFluidInput;
import com.example.multiblocky.tile.TileFluidOutput;
import com.example.multiblocky.tile.TileItemInput;
import com.example.multiblocky.tile.TileItemOutput;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockRegistry {
    
    // 机器控制器
    public static Block machineController;
    
    // 机器外壳
    public static Block machineCasing;
    
    // 能量输入/输出
    public static Block energyInput;
    public static Block energyOutput;
    
    // 物品输入/输出
    public static Block itemInput;
    public static Block itemOutput;
    
    // 流体输入/输出
    public static Block fluidInput;
    public static Block fluidOutput;
    
    public static void registerBlocks() {
        machineController = new BlockMachineController();
        registerBlock(machineController, "machine_controller");
        
        machineCasing = new BlockMachineCasing();
        registerBlock(machineCasing, "machine_casing");
        
        energyInput = new BlockEnergyInput();
        registerBlock(energyInput, "energy_input");
        
        energyOutput = new BlockEnergyOutput();
        registerBlock(energyOutput, "energy_output");
        
        itemInput = new BlockItemInput();
        registerBlock(itemInput, "item_input");
        
        itemOutput = new BlockItemOutput();
        registerBlock(itemOutput, "item_output");
        
        fluidInput = new BlockFluidInput();
        registerBlock(fluidInput, "fluid_input");
        
        fluidOutput = new BlockFluidOutput();
        registerBlock(fluidOutput, "fluid_output");
    }
    
    private static void registerBlock(Block block, String name) {
        block.setBlockName(MultiBlocky.MODID + "." + name);
        block.setBlockTextureName(MultiBlocky.MODID + ":" + name);
        GameRegistry.registerBlock(block, name);
    }
    
    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileMachineController.class, MultiBlocky.MODID + "_machine_controller");
        GameRegistry.registerTileEntity(TileEnergyInput.class, MultiBlocky.MODID + "_energy_input");
        GameRegistry.registerTileEntity(TileEnergyOutput.class, MultiBlocky.MODID + "_energy_output");
        GameRegistry.registerTileEntity(TileFluidInput.class, MultiBlocky.MODID + "_fluid_input");
        GameRegistry.registerTileEntity(TileFluidOutput.class, MultiBlocky.MODID + "_fluid_output");
        GameRegistry.registerTileEntity(TileItemInput.class, MultiBlocky.MODID + "_item_input");
        GameRegistry.registerTileEntity(TileItemOutput.class, MultiBlocky.MODID + "_item_output");
    }
}
