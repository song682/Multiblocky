package com.example.multiblocky.common.registry;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.item.ItemBindingStick;
import com.example.multiblocky.item.ItemBlueprint;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemRegistry {
    
    public static Item blueprint;
    public static Item bindingStick;
    
    public static void registerItems() {
        // 注册蓝图物品
        blueprint = new ItemBlueprint();
        registerItem(blueprint, "blue_print");
        
        // 注册绑定棒物品
        bindingStick = new ItemBindingStick();
        registerItem(bindingStick, "binding_stick");
        
        // 注册合成配方
        registerRecipes();
    }
    
    private static void registerRecipes() {
        // 蓝图合成：纸 + 纸 + 纸 / 纸 + 钻石 + 纸 / 纸 + 纸 + 纸
        GameRegistry.addRecipe(new ItemStack(blueprint),
            "PPP",
            "PDP",
            "PPP",
            'P', Items.paper,
            'D', Items.diamond
        );
        
        // 绑定棒合成：木棍 + 末影珍珠
        GameRegistry.addRecipe(new ItemStack(bindingStick),
            " E",
            "S ",
            'S', Items.stick,
            'E', Items.ender_pearl
        );
    }
    
    private static void registerItem(Item item, String name) {
        item.setUnlocalizedName(MultiBlocky.MODID + "." + name);
        item.setTextureName(MultiBlocky.MODID + ":" + name);
        GameRegistry.registerItem(item, name);
    }
}
