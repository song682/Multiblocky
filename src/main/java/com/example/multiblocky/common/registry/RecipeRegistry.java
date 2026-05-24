package com.example.multiblocky.common.registry;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.crafting.MachineRecipe;
import com.example.multiblocky.machine.MachineDefinition;
import com.example.multiblocky.machine.MachineDefinitionRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配方注册表。
 *
 * <ul>
 *   <li>存储所有机器的配方列表（按 machineId 分组）。</li>
 *   <li>在 init 阶段从 {@link MachineDefinitionRegistry} 的内置配方中批量导入。</li>
 *   <li>供 CraftTweaker/MineTweaker 在 postInit 之前动态增删。</li>
 * </ul>
 */
public class RecipeRegistry {

    /** machineId → recipes */
    private static final Map<String, List<MachineRecipe>> RECIPES = new HashMap<String, List<MachineRecipe>>();

    // ── 初始化（从 MachineDefinition 中导入内置配方） ───────────────────────
    public static void loadRecipes() {
        MultiBlocky.logger.info("[MultiBlocky] Loading built-in recipes...");
        for (MachineDefinition def : MachineDefinitionRegistry.getAll().values()) {
            for (MachineRecipe r : def.getBuiltinRecipes()) {
                registerRecipe(r);
            }
        }
    }

    // ── 注册 / 移除 ──────────────────────────────────────────────────────────
    public static void registerRecipe(MachineRecipe recipe) {
        String mid = recipe.getMachineId();
        if (!RECIPES.containsKey(mid)) {
            RECIPES.put(mid, new ArrayList<MachineRecipe>());
        }
        RECIPES.get(mid).add(recipe);
    }

    public static boolean removeRecipe(String machineId, String recipeId) {
        List<MachineRecipe> list = RECIPES.get(machineId);
        if (list == null) return false;
        return list.removeIf(r -> r.getRecipeId().equals(recipeId));
    }

    // ── 查询 ─────────────────────────────────────────────────────────────────

    /** 获取指定机器的所有配方（只读快照）。 */
    public static List<MachineRecipe> getRecipesForMachine(String machineId) {
        List<MachineRecipe> list = RECIPES.get(machineId);
        return list != null ? new ArrayList<MachineRecipe>(list) : new ArrayList<MachineRecipe>();
    }

    /** 在指定机器的配方列表中寻找第一条匹配的配方。 */
    public static MachineRecipe findMatchingRecipe(String machineId,
                                                    List<net.minecraft.item.ItemStack> items,
                                                    List<net.minecraftforge.fluids.FluidStack> fluids) {
        for (MachineRecipe recipe : getRecipesForMachine(machineId)) {
            if (recipeMatches(recipe, items, fluids)) return recipe;
        }
        return null;
    }

    private static boolean recipeMatches(MachineRecipe recipe,
                                          List<net.minecraft.item.ItemStack> items,
                                          List<net.minecraftforge.fluids.FluidStack> fluids) {
        // 检查所有物品输入是否被 items 覆盖
        outer:
        for (net.minecraft.item.ItemStack req : recipe.getItemInputs()) {
            for (net.minecraft.item.ItemStack avail : items) {
                if (MachineRecipe.itemMatches(req, avail)) continue outer;
            }
            return false;
        }
        // 检查所有流体输入
        outer2:
        for (net.minecraftforge.fluids.FluidStack req : recipe.getFluidInputs()) {
            if (req == null) continue;
            for (net.minecraftforge.fluids.FluidStack avail : fluids) {
                if (avail != null && avail.containsFluid(req)) continue outer2;
            }
            return false;
        }
        return true;
    }
}
