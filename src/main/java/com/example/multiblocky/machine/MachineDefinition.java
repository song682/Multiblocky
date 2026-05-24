package com.example.multiblocky.machine;

import com.example.multiblocky.crafting.MachineRecipe;
import com.example.multiblocky.gui.GuiConfig;
import com.example.multiblocky.structure.MachineStructure;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 一台机器的完整定义：包含结构、GUI布局、内置配方。
 * 既可由 JSON 文件整体定义，也可由 CraftTweaker 脚本注册。
 */
public class MachineDefinition {

    private final String id;
    private final String name;
    private final MachineStructure structure;
    private final GuiConfig guiConfig;
    private final List<MachineRecipe> builtinRecipes;
    private final ItemStack catalyst; // 催化剂物品（用于多方块结构成型）

    public MachineDefinition(String id, String name,
                             MachineStructure structure,
                             GuiConfig guiConfig,
                             List<MachineRecipe> builtinRecipes) {
        this(id, name, structure, guiConfig, builtinRecipes, null);
    }

    public MachineDefinition(String id, String name,
                             MachineStructure structure,
                             GuiConfig guiConfig,
                             List<MachineRecipe> builtinRecipes,
                             ItemStack catalyst) {
        this.id = id;
        this.name = name;
        this.structure = structure;
        this.guiConfig = guiConfig;
        this.builtinRecipes = builtinRecipes != null ? builtinRecipes : new ArrayList<MachineRecipe>();
        this.catalyst = catalyst;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public MachineStructure getStructure() { return structure; }
    public GuiConfig getGuiConfig() { return guiConfig; }
    public List<MachineRecipe> getBuiltinRecipes() { return builtinRecipes; }
    public ItemStack getCatalyst() { return catalyst; }
    public boolean hasCatalyst() { return catalyst != null; }
}
