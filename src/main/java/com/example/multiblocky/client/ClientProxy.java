package com.example.multiblocky.client;

import com.example.multiblocky.common.CommonProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        // 客户端特有的预初始化
    }
    
    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        // 客户端特有的初始化
        registerRenderers();
    }
    
    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        // 客户端特有的后初始化
    }
    
    @Override
    public void registerRenderers() {
        // 注册方块和物品的渲染器
    }
}
