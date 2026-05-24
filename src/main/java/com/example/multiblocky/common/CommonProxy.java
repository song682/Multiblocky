package com.example.multiblocky.common;

import com.example.multiblocky.MultiBlocky;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class CommonProxy implements IGuiHandler {
    
    public void preInit(FMLPreInitializationEvent event) {
        // 客户端/服务端通用的预初始化
    }
    
    public void init(FMLInitializationEvent event) {
        // 客户端/服务端通用的初始化
    }
    
    public void postInit(FMLPostInitializationEvent event) {
        // 客户端/服务端通用的后初始化
    }
    
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        // 服务端GUI处理
        return null;
    }
    
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        // 客户端GUI处理 - 在ClientProxy中实现
        return null;
    }
    
    public void registerRenderers() {
        // 在ClientProxy中实现
    }
}
